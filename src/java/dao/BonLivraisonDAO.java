package dao;

import beans.BonLivraison;
import beans.LigneBL;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import util.RegleMetierException;

public class BonLivraisonDAO {

    // quantites: id_ligne_commande -> quantity to deliver now (0 = nothing for that line)
    // Everything happens in ONE transaction. Returns the id of the new BL.
    public int creer(int idCommande, LocalDate date, Map<Integer, Integer> quantites)
            throws SQLException, RegleMetierException {
        try (Connection cnx = DBConnexion.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                int id = creerDansTransaction(cnx, idCommande, date, quantites);
                cnx.commit();
                return id;
            } catch (SQLException | RegleMetierException | RuntimeException e) {
                cnx.rollback();       // nothing of the BL survives: no header, no lines, no stock change
                throw e;
            }
        }
    }

    private int creerDansTransaction(Connection cnx, int idCommande, LocalDate date,
            Map<Integer, Integer> quantites)
            throws SQLException, RegleMetierException {

        // 1. Lock the order row: concurrent deliveries of the same order wait here
        String statut = null;
        LocalDate dateCommande = null;
        try (PreparedStatement ps = cnx.prepareStatement(
                "SELECT statut, date_commande FROM COMMANDE WITH (UPDLOCK, ROWLOCK) WHERE id_commande = ?")) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new RegleMetierException("Commande introuvable.");
                }
                statut = rs.getString("statut");
                dateCommande = rs.getDate("date_commande").toLocalDate();
            }
        }
        if (!"VALIDEE".equals(statut) && !"PARTIELLEMENT_LIVREE".equals(statut)) {
            throw new RegleMetierException("Cette commande n'est pas livrable (statut : " + statut + ").");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new RegleMetierException("La date du bon de livraison ne peut pas être dans le futur.");
        }
        if (date.isBefore(dateCommande)) {
            throw new RegleMetierException("La date du bon de livraison ne peut pas précéder celle de la commande ("
                    + dateCommande + ").");
        }

        // 2. Remaining quantity per order line, computed now that the order is locked
        Map<Integer, Integer> reste = new LinkedHashMap<>();
        Map<Integer, Integer> produit = new HashMap<>();
        Map<Integer, String> reference = new HashMap<>();
        String sqlReste
                = "SELECT lc.id_ligne, lc.id_produit, p.reference, "
                + "lc.quantite - COALESCE(SUM(lb.quantite_livree), 0) AS reste "
                + "FROM LIGNE_COMMANDE lc "
                + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                + "LEFT JOIN LIGNE_BL lb ON lb.id_ligne_commande = lc.id_ligne "
                + "WHERE lc.id_commande = ? "
                + "GROUP BY lc.id_ligne, lc.id_produit, p.reference, lc.quantite";
        try (PreparedStatement ps = cnx.prepareStatement(sqlReste)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idLigne = rs.getInt("id_ligne");
                    reste.put(idLigne, rs.getInt("reste"));
                    produit.put(idLigne, rs.getInt("id_produit"));
                    reference.put(idLigne, rs.getString("reference"));
                }
            }
        }

        // 3. Check the requested quantities
        int totalDemande = 0;
        for (Map.Entry<Integer, Integer> e : quantites.entrySet()) {
            Integer r = reste.get(e.getKey());
            if (r == null) {
                throw new RegleMetierException("Ligne de commande inconnue.");
            }
            int q = e.getValue();
            if (q < 0) {
                throw new RegleMetierException("Une quantité ne peut pas être négative.");
            }
            if (q > r) {
                throw new RegleMetierException("Quantité trop grande pour " + reference.get(e.getKey())
                        + " : reste à livrer = " + r + ".");
            }
            totalDemande += q;
        }
        if (totalDemande == 0) {
            throw new RegleMetierException("Saisissez au moins une quantité à livrer.");
        }

        // 4. BL header, then its real number (needs the generated id)
        String provisoire = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 15);
        int idBl;
        try (PreparedStatement ps = cnx.prepareStatement(
                "INSERT INTO BON_LIVRAISON(numero, date_bl, statut, id_commande) VALUES (?, ?, 'EMIS', ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, provisoire);
            ps.setDate(2, java.sql.Date.valueOf(date));
            ps.setInt(3, idCommande);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                idBl = rs.getInt(1);
            }
        }
        try (PreparedStatement ps = cnx.prepareStatement("UPDATE BON_LIVRAISON SET numero = ? WHERE id_bl = ?")) {
            ps.setString(1, String.format("BL-%d-%05d", date.getYear(), idBl));
            ps.setInt(2, idBl);
            ps.executeUpdate();
        }

        // 5. Lines + stock. If the stock is insufficient, everything is rolled back by the caller.
        try (PreparedStatement insLigne = cnx.prepareStatement(
                "INSERT INTO LIGNE_BL(id_bl, id_ligne_commande, quantite_livree) VALUES (?,?,?)"); PreparedStatement majStock = cnx.prepareStatement(
                        "UPDATE PRODUIT SET quantite_stock = quantite_stock - ? "
                        + "WHERE id_produit = ? AND quantite_stock >= ?")) {
            for (Map.Entry<Integer, Integer> e : quantites.entrySet()) {
                int q = e.getValue();
                if (q == 0) {
                    continue;
                }
                insLigne.setInt(1, idBl);
                insLigne.setInt(2, e.getKey());
                insLigne.setInt(3, q);
                insLigne.executeUpdate();

                majStock.setInt(1, q);
                majStock.setInt(2, produit.get(e.getKey()));
                majStock.setInt(3, q);
                if (majStock.executeUpdate() == 0) {
                    throw new RegleMetierException("Stock insuffisant pour la référence "
                            + reference.get(e.getKey()) + ".");
                }
            }
        }

        // 6. New order status
        int resteTotal = -totalDemande;
        for (int r : reste.values()) {
            resteTotal += r;
        }
        try (PreparedStatement ps = cnx.prepareStatement("UPDATE COMMANDE SET statut = ? WHERE id_commande = ?")) {
            ps.setString(1, resteTotal == 0 ? "LIVREE" : "PARTIELLEMENT_LIVREE");
            ps.setInt(2, idCommande);
            ps.executeUpdate();
        }
        return idBl;
    }

    // ---------- reading ----------
    // idCommande <= 0 -> all delivery notes
    public List<BonLivraison> listerParCommande(int idCommande) throws SQLException {
        String sql
                = "SELECT bl.id_bl, bl.numero, bl.date_bl, bl.statut, bl.id_commande, co.numero AS numero_commande, "
                + "cl.id_client, cl.raison_sociale, COALESCE(SUM(lb.quantite_livree), 0) AS total_quantite "
                + "FROM BON_LIVRAISON bl "
                + "JOIN COMMANDE co ON co.id_commande = bl.id_commande "
                + "JOIN CLIENT cl ON cl.id_client = co.id_client "
                + "LEFT JOIN LIGNE_BL lb ON lb.id_bl = bl.id_bl "
                + (idCommande > 0 ? "WHERE bl.id_commande = ? " : "")
                + "GROUP BY bl.id_bl, bl.numero, bl.date_bl, bl.statut, bl.id_commande, co.numero, "
                + "cl.id_client, cl.raison_sociale "
                + "ORDER BY bl.date_bl DESC, bl.id_bl DESC";
        List<BonLivraison> liste = new ArrayList<>();
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (idCommande > 0) {
                ps.setInt(1, idCommande);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BonLivraison b = new BonLivraison();
                    b.setIdBl(rs.getInt("id_bl"));
                    b.setNumero(rs.getString("numero"));
                    b.setDateBl(rs.getDate("date_bl").toLocalDate());
                    b.setStatut(rs.getString("statut"));
                    b.setIdCommande(rs.getInt("id_commande"));
                    b.setNumeroCommande(rs.getString("numero_commande"));
                    b.setIdClient(rs.getInt("id_client"));
                    b.setNomClient(rs.getString("raison_sociale"));
                    b.setTotalQuantite(rs.getInt("total_quantite"));
                    liste.add(b);
                }
            }
        }
        return liste;
    }

    // BL with its lines, or null
    public BonLivraison trouver(int id) throws SQLException {
        String sqlEntete
                = "SELECT bl.id_bl, bl.numero, bl.date_bl, bl.statut, bl.id_commande, co.numero AS numero_commande, "
                + "cl.id_client, cl.raison_sociale "
                + "FROM BON_LIVRAISON bl "
                + "JOIN COMMANDE co ON co.id_commande = bl.id_commande "
                + "JOIN CLIENT cl ON cl.id_client = co.id_client "
                + "WHERE bl.id_bl = ?";
        String sqlLignes
                = "SELECT lb.id_ligne_bl, lb.id_bl, lb.id_ligne_commande, lb.quantite_livree, p.reference, p.designation "
                + "FROM LIGNE_BL lb "
                + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
                + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                + "WHERE lb.id_bl = ? ORDER BY lb.id_ligne_bl";
        BonLivraison b = new BonLivraison();
        try (Connection cnx = DBConnexion.getConnection()) {
            try (PreparedStatement ps = cnx.prepareStatement(sqlEntete)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    b.setIdBl(rs.getInt("id_bl"));
                    b.setNumero(rs.getString("numero"));
                    b.setDateBl(rs.getDate("date_bl").toLocalDate());
                    b.setStatut(rs.getString("statut"));
                    b.setIdCommande(rs.getInt("id_commande"));
                    b.setNumeroCommande(rs.getString("numero_commande"));
                    b.setIdClient(rs.getInt("id_client"));
                    b.setNomClient(rs.getString("raison_sociale"));
                }
            }
            int total = 0;
            try (PreparedStatement ps = cnx.prepareStatement(sqlLignes)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneBL l = new LigneBL();
                        l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                        l.setIdBl(rs.getInt("id_bl"));
                        l.setIdLigneCommande(rs.getInt("id_ligne_commande"));
                        l.setQuantiteLivree(rs.getInt("quantite_livree"));
                        l.setReference(rs.getString("reference"));
                        l.setDesignation(rs.getString("designation"));
                        b.getLignes().add(l);
                        total += l.getQuantiteLivree();
                    }
                }
            }
            b.setTotalQuantite(total);
        }
        return b;
    }
}
