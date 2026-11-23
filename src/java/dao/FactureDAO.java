package dao;

import beans.Client;
import beans.Facture;
import beans.LigneFacture;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import util.RegleMetierException;

public class FactureDAO {

    private static final String SELECT_ENTETE
            = "SELECT f.id_facture, f.numero, f.date_facture, f.montant_ht, f.montant_tva, f.montant_ttc, f.statut, "
            + "f.id_client, cl.raison_sociale, "
            + "COALESCE((SELECT SUM(r.montant) FROM REGLEMENT r WHERE r.id_facture = f.id_facture), 0) AS regle "
            + "FROM FACTURE f JOIN CLIENT cl ON cl.id_client = f.id_client ";

    // ---------- what can still be invoiced ----------
    // Clients that have at least one delivered quantity not yet invoiced
    public List<Client> clientsAFacturer() throws SQLException {
        String sql
                = "SELECT cl.id_client, cl.raison_sociale FROM CLIENT cl WHERE EXISTS ("
                + " SELECT 1 FROM LIGNE_BL lb "
                + " JOIN BON_LIVRAISON bl ON bl.id_bl = lb.id_bl "
                + " JOIN COMMANDE co ON co.id_commande = bl.id_commande "
                + " WHERE co.id_client = cl.id_client "
                + " AND lb.quantite_livree > COALESCE((SELECT SUM(lf.quantite_facturee) FROM LIGNE_FACTURE lf "
                + "      JOIN FACTURE f ON f.id_facture = lf.id_facture "
                + "      WHERE lf.id_ligne_bl = lb.id_ligne_bl AND f.statut <> 'ANNULEE'), 0)) "
                + "ORDER BY cl.raison_sociale";
        List<Client> liste = new ArrayList<>();
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Client c = new Client();
                c.setIdClient(rs.getInt("id_client"));
                c.setRaisonSociale(rs.getString("raison_sociale"));
                liste.add(c);
            }
        }
        return liste;
    }

    // Remaining (not yet invoiced) BL lines of a client. quantiteFacturee = quantity still to invoice.
    public List<LigneFacture> lignesAFacturer(int idClient) throws SQLException {
        try (Connection cnx = DBConnexion.getConnection()) {
            return chargerLignes(cnx, "co.id_client = ? AND bl.statut = 'EMIS'", Arrays.asList(idClient));
        }
    }

    // 'condition' is a fixed internal string with ? placeholders (never user text)
    private List<LigneFacture> chargerLignes(Connection cnx, String condition, List<Integer> params)
            throws SQLException {
        String reste = "lb.quantite_livree - COALESCE(SUM(CASE WHEN f.statut <> 'ANNULEE' "
                + "THEN lf.quantite_facturee ELSE 0 END), 0)";
        String sql
                = "SELECT lb.id_ligne_bl, bl.id_bl, bl.numero AS numero_bl, bl.date_bl, p.reference, p.designation, "
                + "lc.prix_unitaire_ht, lc.taux_tva, " + reste + " AS reste "
                + "FROM LIGNE_BL lb "
                + "JOIN BON_LIVRAISON bl ON bl.id_bl = lb.id_bl "
                + "JOIN COMMANDE co ON co.id_commande = bl.id_commande "
                + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
                + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                + "LEFT JOIN LIGNE_FACTURE lf ON lf.id_ligne_bl = lb.id_ligne_bl "
                + "LEFT JOIN FACTURE f ON f.id_facture = lf.id_facture "
                + "WHERE " + condition + " "
                + "GROUP BY lb.id_ligne_bl, bl.id_bl, bl.numero, bl.date_bl, p.reference, p.designation, "
                + "lc.prix_unitaire_ht, lc.taux_tva, lb.quantite_livree "
                + "HAVING " + reste + " > 0 "
                + "ORDER BY bl.date_bl, bl.id_bl, lb.id_ligne_bl";
        List<LigneFacture> liste = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setInt(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneFacture l = new LigneFacture();
                    l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                    l.setIdBl(rs.getInt("id_bl"));
                    l.setNumeroBl(rs.getString("numero_bl"));
                    l.setDateBl(rs.getDate("date_bl").toLocalDate());
                    l.setReference(rs.getString("reference"));
                    l.setDesignation(rs.getString("designation"));
                    l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    l.setTauxTva(rs.getBigDecimal("taux_tva"));
                    l.setQuantiteFacturee(rs.getInt("reste"));
                    liste.add(l);
                }
            }
        }
        return liste;
    }

    // ---------- creation (one transaction) ----------
    public int creer(int idClient, LocalDate date, Collection<Integer> idsBl)
            throws SQLException, RegleMetierException {
        try (Connection cnx = DBConnexion.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                int id = creerDansTransaction(cnx, idClient, date, idsBl);
                cnx.commit();
                return id;
            } catch (SQLException | RegleMetierException | RuntimeException e) {
                cnx.rollback();
                throw e;
            }
        }
    }

    private int creerDansTransaction(Connection cnx, int idClient, LocalDate date, Collection<Integer> idsBl)
            throws SQLException, RegleMetierException {
        if (idClient <= 0) {
            throw new RegleMetierException("Choisissez un client.");
        }
        if (idsBl.isEmpty()) {
            throw new RegleMetierException("Sélectionnez au moins un bon de livraison.");
        }
        TreeSet<Integer> ids = new TreeSet<>(idsBl);          // ascending order: no deadlock between two invoices

        // 1. Lock each BL row, check it belongs to the client
        Map<Integer, String> numeros = new HashMap<>();
        LocalDate dateMax = null;
        for (int idBl : ids) {
            try (PreparedStatement ps = cnx.prepareStatement(
                    "SELECT bl.numero, bl.statut, bl.date_bl, co.id_client "
                    + "FROM BON_LIVRAISON bl WITH (UPDLOCK, ROWLOCK) "
                    + "JOIN COMMANDE co ON co.id_commande = bl.id_commande WHERE bl.id_bl = ?")) {
                ps.setInt(1, idBl);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new RegleMetierException("Bon de livraison introuvable.");
                    }
                    if (rs.getInt("id_client") != idClient) {
                        throw new RegleMetierException("Tous les bons de livraison doivent appartenir au client choisi.");
                    }
                    if (!"EMIS".equals(rs.getString("statut"))) {
                        throw new RegleMetierException("Le bon " + rs.getString("numero") + " n'est pas facturable.");
                    }
                    numeros.put(idBl, rs.getString("numero"));
                    LocalDate d = rs.getDate("date_bl").toLocalDate();
                    if (dateMax == null || d.isAfter(dateMax)) {
                        dateMax = d;
                    }
                }
            }
        }

        // 2. Remaining quantities, read AFTER the locks
        StringBuilder in = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            in.append(i == 0 ? "?" : ",?");
        }
        List<LigneFacture> lignes = chargerLignes(cnx, "lb.id_bl IN (" + in + ")", new ArrayList<>(ids));

        Set<Integer> avecReste = new HashSet<>();
        for (LigneFacture l : lignes) {
            avecReste.add(l.getIdBl());
        }
        for (int idBl : ids) {
            if (!avecReste.contains(idBl)) {
                throw new RegleMetierException("Le bon de livraison " + numeros.get(idBl)
                        + " est déjà entièrement facturé.");
            }
        }

        // 3. Date rules
        if (date.isAfter(LocalDate.now())) {
            throw new RegleMetierException("La date de la facture ne peut pas être dans le futur.");
        }
        if (date.isBefore(dateMax)) {
            throw new RegleMetierException("La date de la facture ne peut pas précéder celle du dernier bon de livraison ("
                    + dateMax + ").");
        }

        // 4. Totals = sums of the lines
        java.math.BigDecimal ht = java.math.BigDecimal.ZERO, tva = java.math.BigDecimal.ZERO;
        for (LigneFacture l : lignes) {
            ht = ht.add(l.getMontantHt());
            tva = tva.add(l.getMontantTva());
        }
        java.math.BigDecimal ttc = ht.add(tva);

        // 5. Header, then its real number
        String provisoire = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 15);
        int idFacture;
        try (PreparedStatement ps = cnx.prepareStatement(
                "INSERT INTO FACTURE(numero, date_facture, montant_ht, montant_tva, montant_ttc, statut, id_client) "
                + "VALUES (?, ?, ?, ?, ?, 'NON_REGLEE', ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, provisoire);
            ps.setDate(2, java.sql.Date.valueOf(date));
            ps.setBigDecimal(3, ht);
            ps.setBigDecimal(4, tva);
            ps.setBigDecimal(5, ttc);
            ps.setInt(6, idClient);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                idFacture = rs.getInt(1);
            }
        }
        try (PreparedStatement ps = cnx.prepareStatement("UPDATE FACTURE SET numero = ? WHERE id_facture = ?")) {
            ps.setString(1, String.format("FAC-%d-%05d", date.getYear(), idFacture));
            ps.setInt(2, idFacture);
            ps.executeUpdate();
        }

        // 6. Lines (price and VAT frozen from the order line)
        try (PreparedStatement ps = cnx.prepareStatement(
                "INSERT INTO LIGNE_FACTURE(id_facture, id_ligne_bl, quantite_facturee, prix_unitaire_ht, taux_tva) "
                + "VALUES (?,?,?,?,?)")) {
            for (LigneFacture l : lignes) {
                ps.setInt(1, idFacture);
                ps.setInt(2, l.getIdLigneBl());
                ps.setInt(3, l.getQuantiteFacturee());
                ps.setBigDecimal(4, l.getPrixUnitaireHt());
                ps.setBigDecimal(5, l.getTauxTva());
                ps.addBatch();
            }
            ps.executeBatch();
        }
        return idFacture;
    }

    // Only an unpaid invoice with no payment. Returns the number of rows changed (0 = refused).
    public int annuler(int id) throws SQLException {
        String sql = "UPDATE FACTURE SET statut = 'ANNULEE' WHERE id_facture = ? AND statut = 'NON_REGLEE' "
                + "AND NOT EXISTS (SELECT 1 FROM REGLEMENT WHERE id_facture = ?)";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    // ---------- reading ----------
    public List<Facture> lister(String numero, int idClient, String statut) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_ENTETE).append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (numero != null && !numero.isEmpty()) {
            sql.append(" AND f.numero LIKE ?");
            params.add("%" + numero + "%");
        }
        if (idClient > 0) {
            sql.append(" AND f.id_client = ?");
            params.add(idClient);
        }
        if (statut != null && !statut.isEmpty()) {
            sql.append(" AND f.statut = ?");
            params.add(statut);
        }
        sql.append(" ORDER BY f.date_facture DESC, f.id_facture DESC");

        List<Facture> liste = new ArrayList<>();
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapEntete(rs));
                }
            }
        }
        return liste;
    }

    // Invoice with its lines, or null
    public Facture trouver(int id) throws SQLException {
        String sqlLignes
                = "SELECT lf.id_ligne_facture, lf.id_facture, lf.id_ligne_bl, lf.quantite_facturee, "
                + "lf.prix_unitaire_ht, lf.taux_tva, bl.id_bl, bl.numero AS numero_bl, bl.date_bl, "
                + "p.reference, p.designation "
                + "FROM LIGNE_FACTURE lf "
                + "JOIN LIGNE_BL lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                + "JOIN BON_LIVRAISON bl ON bl.id_bl = lb.id_bl "
                + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
                + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                + "WHERE lf.id_facture = ? ORDER BY lf.id_ligne_facture";
        Facture f;
        try (Connection cnx = DBConnexion.getConnection()) {
            try (PreparedStatement ps = cnx.prepareStatement(SELECT_ENTETE + "WHERE f.id_facture = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    f = mapEntete(rs);
                }
            }
            try (PreparedStatement ps = cnx.prepareStatement(sqlLignes)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneFacture l = new LigneFacture();
                        l.setIdLigneFacture(rs.getInt("id_ligne_facture"));
                        l.setIdFacture(rs.getInt("id_facture"));
                        l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                        l.setIdBl(rs.getInt("id_bl"));
                        l.setNumeroBl(rs.getString("numero_bl"));
                        l.setDateBl(rs.getDate("date_bl").toLocalDate());
                        l.setQuantiteFacturee(rs.getInt("quantite_facturee"));
                        l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                        l.setTauxTva(rs.getBigDecimal("taux_tva"));
                        l.setReference(rs.getString("reference"));
                        l.setDesignation(rs.getString("designation"));
                        f.getLignes().add(l);
                    }
                }
            }
        }
        return f;
    }

    // Invoices that contain at least one line delivered for this order
    public List<Facture> listerParCommande(int idCommande) throws SQLException {
        String sql
                = "SELECT DISTINCT f.id_facture, f.numero, f.date_facture, f.montant_ttc, f.statut "
                + "FROM FACTURE f "
                + "JOIN LIGNE_FACTURE lf ON lf.id_facture = f.id_facture "
                + "JOIN LIGNE_BL lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                + "JOIN BON_LIVRAISON bl ON bl.id_bl = lb.id_bl "
                + "WHERE bl.id_commande = ? ORDER BY f.id_facture";
        List<Facture> liste = new ArrayList<>();
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Facture f = new Facture();
                    f.setIdFacture(rs.getInt("id_facture"));
                    f.setNumero(rs.getString("numero"));
                    f.setDateFacture(rs.getDate("date_facture").toLocalDate());
                    f.setMontantTtc(rs.getBigDecimal("montant_ttc"));
                    f.setStatut(rs.getString("statut"));
                    liste.add(f);
                }
            }
        }
        return liste;
    }

    private Facture mapEntete(ResultSet rs) throws SQLException {
        Facture f = new Facture();
        f.setIdFacture(rs.getInt("id_facture"));
        f.setNumero(rs.getString("numero"));
        f.setDateFacture(rs.getDate("date_facture").toLocalDate());
        f.setMontantHt(rs.getBigDecimal("montant_ht"));
        f.setMontantTva(rs.getBigDecimal("montant_tva"));
        f.setMontantTtc(rs.getBigDecimal("montant_ttc"));
        f.setStatut(rs.getString("statut"));
        f.setIdClient(rs.getInt("id_client"));
        f.setNomClient(rs.getString("raison_sociale"));
        f.setMontantRegle(rs.getBigDecimal("regle"));
        return f;
    }
}
