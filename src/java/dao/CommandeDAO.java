package dao;

import beans.Commande;
import beans.LigneCommande;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CommandeDAO {

    // Search: any filter can be neutral (idClient <= 0, null dates, empty status)
    public List<Commande> lister(int idClient, LocalDate du, LocalDate au, String statut) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT co.id_commande, co.numero, co.date_commande, co.statut, co.id_client, cl.raison_sociale, "
                + "COALESCE(SUM(lc.quantite * lc.prix_unitaire_ht), 0) AS total_ht, "
                + "COALESCE(SUM(ROUND(lc.quantite * lc.prix_unitaire_ht * lc.taux_tva / 100.0, 3)), 0) AS total_tva "
                + "FROM COMMANDE co "
                + "JOIN CLIENT cl ON cl.id_client = co.id_client "
                + "LEFT JOIN LIGNE_COMMANDE lc ON lc.id_commande = co.id_commande "
                + "WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (idClient > 0) {
            sql.append(" AND co.id_client = ?");
            params.add(idClient);
        }
        if (du != null) {
            sql.append(" AND co.date_commande >= ?");
            params.add(java.sql.Date.valueOf(du));
        }
        if (au != null) {
            sql.append(" AND co.date_commande <= ?");
            params.add(java.sql.Date.valueOf(au));
        }
        if (statut != null && !statut.isEmpty()) {
            sql.append(" AND co.statut = ?");
            params.add(statut);
        }
        sql.append(" GROUP BY co.id_commande, co.numero, co.date_commande, co.statut, co.id_client, cl.raison_sociale "
                + "ORDER BY co.date_commande DESC, co.id_commande DESC");

        List<Commande> liste = new ArrayList<>();
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Commande c = new Commande();
                    c.setIdCommande(rs.getInt("id_commande"));
                    c.setNumero(rs.getString("numero"));
                    c.setDateCommande(rs.getDate("date_commande").toLocalDate());
                    c.setStatut(rs.getString("statut"));
                    c.setIdClient(rs.getInt("id_client"));
                    c.setNomClient(rs.getString("raison_sociale"));
                    c.setTotalHt(rs.getBigDecimal("total_ht"));
                    c.setTotalTva(rs.getBigDecimal("total_tva"));
                    liste.add(c);
                }
            }
        }
        return liste;
    }

    // Order with its lines and computed totals, or null
    public Commande trouver(int id) throws SQLException {
        String sqlEntete
                = "SELECT co.id_commande, co.numero, co.date_commande, co.statut, co.id_client, co.id_utilisateur, "
                + "cl.raison_sociale, cl.actif AS client_actif "
                + "FROM COMMANDE co JOIN CLIENT cl ON cl.id_client = co.id_client WHERE co.id_commande = ?";
        String sqlLignes
                = "SELECT lc.id_ligne, lc.id_commande, lc.id_produit, lc.quantite, lc.prix_unitaire_ht, lc.taux_tva, "
                + "p.reference, p.designation, p.actif AS produit_actif, p.quantite_stock, "
                + "COALESCE((SELECT SUM(lb.quantite_livree) FROM LIGNE_BL lb "
                + "          WHERE lb.id_ligne_commande = lc.id_ligne), 0) AS quantite_livree "
                + "FROM LIGNE_COMMANDE lc JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                + "WHERE lc.id_commande = ? ORDER BY lc.id_ligne";

        Commande c = new Commande();
        try (Connection cnx = DBConnexion.getConnection()) {
            try (PreparedStatement ps = cnx.prepareStatement(sqlEntete)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    c.setIdCommande(rs.getInt("id_commande"));
                    c.setNumero(rs.getString("numero"));
                    c.setDateCommande(rs.getDate("date_commande").toLocalDate());
                    c.setStatut(rs.getString("statut"));
                    c.setIdClient(rs.getInt("id_client"));
                    c.setIdUtilisateur(rs.getInt("id_utilisateur"));
                    c.setNomClient(rs.getString("raison_sociale"));
                    c.setClientActif(rs.getBoolean("client_actif"));
                }
            }
            try (PreparedStatement ps = cnx.prepareStatement(sqlLignes)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneCommande l = new LigneCommande();
                        l.setIdLigne(rs.getInt("id_ligne"));
                        l.setIdCommande(rs.getInt("id_commande"));
                        l.setIdProduit(rs.getInt("id_produit"));
                        l.setQuantite(rs.getInt("quantite"));
                        l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                        l.setTauxTva(rs.getBigDecimal("taux_tva"));
                        l.setReference(rs.getString("reference"));
                        l.setDesignation(rs.getString("designation"));
                        l.setProduitActif(rs.getBoolean("produit_actif"));
                        l.setQuantiteStock(rs.getInt("quantite_stock"));
                        l.setQuantiteLivree(rs.getInt("quantite_livree"));
                        c.getLignes().add(l);
                    }
                }
            }
        }
        c.recalculerTotaux();
        return c;
    }

    // Creates the draft and its number (CMD-year-id) in ONE transaction. Returns the new id.
    public int creer(Commande c) throws SQLException {
        try (Connection cnx = DBConnexion.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                int id;
                // temporary unique number (the real one needs the generated id)
                String provisoire = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 15);
                String sql = "INSERT INTO COMMANDE(numero, date_commande, statut, id_client, id_utilisateur) "
                        + "VALUES (?, ?, 'BROUILLON', ?, ?)";
                try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, provisoire);
                    ps.setDate(2, java.sql.Date.valueOf(c.getDateCommande()));
                    ps.setInt(3, c.getIdClient());
                    ps.setInt(4, c.getIdUtilisateur());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        id = rs.getInt(1);
                    }
                }
                String numero = String.format("CMD-%d-%05d", c.getDateCommande().getYear(), id);
                try (PreparedStatement ps = cnx.prepareStatement("UPDATE COMMANDE SET numero = ? WHERE id_commande = ?")) {
                    ps.setString(1, numero);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
                cnx.commit();
                return id;
            } catch (SQLException e) {
                cnx.rollback();
                throw e;
            }
        }
    }

    // Header edit: only while the order is still a draft. Returns the number of rows changed.
    public int modifierEntete(Commande c) throws SQLException {
        String sql = "UPDATE COMMANDE SET id_client = ?, date_commande = ? "
                + "WHERE id_commande = ? AND statut = 'BROUILLON'";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, c.getIdClient());
            ps.setDate(2, java.sql.Date.valueOf(c.getDateCommande()));
            ps.setInt(3, c.getIdCommande());
            return ps.executeUpdate();
        }
    }

    public void ajouterLigne(LigneCommande l) throws SQLException {
        String sql = "INSERT INTO LIGNE_COMMANDE(id_commande, id_produit, quantite, prix_unitaire_ht, taux_tva) "
                + "VALUES (?,?,?,?,?)";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, l.getIdCommande());
            ps.setInt(2, l.getIdProduit());
            ps.setInt(3, l.getQuantite());
            ps.setBigDecimal(4, l.getPrixUnitaireHt());
            ps.setBigDecimal(5, l.getTauxTva());
            ps.executeUpdate();
        }
    }

    public int supprimerLigne(int idLigne, int idCommande) throws SQLException {
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(
                "DELETE FROM LIGNE_COMMANDE WHERE id_ligne = ? AND id_commande = ?")) {
            ps.setInt(1, idLigne);
            ps.setInt(2, idCommande);
            return ps.executeUpdate();
        }
    }

    // Guarded status change: 0 rows means the order was not in the expected status
    public int changerStatut(int id, String ancien, String nouveau) throws SQLException {
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(
                "UPDATE COMMANDE SET statut = ? WHERE id_commande = ? AND statut = ?")) {
            ps.setString(1, nouveau);
            ps.setInt(2, id);
            ps.setString(3, ancien);
            return ps.executeUpdate();
        }
    }

    // Cancels a draft or validated order, but never one that already has a delivery note
    public int annuler(int id) throws SQLException {
        String sql = "UPDATE COMMANDE SET statut = 'ANNULEE' WHERE id_commande = ? "
                + "AND statut IN ('BROUILLON','VALIDEE') "
                + "AND NOT EXISTS (SELECT 1 FROM BON_LIVRAISON WHERE id_commande = ?)";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }
    // TTC of the quantities delivered but not yet invoiced (cancelled invoices do not count)

    public java.math.BigDecimal resteAFacturerTtc(int idCommande) throws SQLException {
        String sql
                = "SELECT COALESCE(SUM(ROUND(x.reste * x.prix, 3) + ROUND(x.reste * x.prix * x.tva / 100.0, 3)), 0) "
                + "FROM ( "
                + "  SELECT lb.quantite_livree - COALESCE(SUM(CASE WHEN f.statut <> 'ANNULEE' "
                + "         THEN lf.quantite_facturee ELSE 0 END), 0) AS reste, "
                + "         lc.prix_unitaire_ht AS prix, lc.taux_tva AS tva "
                + "  FROM LIGNE_BL lb "
                + "  JOIN BON_LIVRAISON bl ON bl.id_bl = lb.id_bl "
                + "  JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
                + "  LEFT JOIN LIGNE_FACTURE lf ON lf.id_ligne_bl = lb.id_ligne_bl "
                + "  LEFT JOIN FACTURE f ON f.id_facture = lf.id_facture "
                + "  WHERE bl.id_commande = ? "
                + "  GROUP BY lb.id_ligne_bl, lb.quantite_livree, lc.prix_unitaire_ht, lc.taux_tva "
                + ") x";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1).setScale(3, java.math.RoundingMode.HALF_UP);
            }
        }
    }
}
