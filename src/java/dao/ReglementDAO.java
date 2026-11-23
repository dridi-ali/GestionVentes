package dao;

import beans.Reglement;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import util.RegleMetierException;

public class ReglementDAO {

    private static final String SELECT
            = "SELECT r.id_reglement, r.id_facture, r.date_reglement, r.montant, r.mode_reglement, r.reference, "
            + "f.numero AS numero_facture, cl.raison_sociale "
            + "FROM REGLEMENT r "
            + "JOIN FACTURE f ON f.id_facture = r.id_facture "
            + "JOIN CLIENT cl ON cl.id_client = f.id_client ";

    // ---------- creation (one transaction) ----------
    public int creer(int idFacture, LocalDate date, BigDecimal montant, String mode, String reference)
            throws SQLException, RegleMetierException {
        try (Connection cnx = DBConnexion.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                int id = creerDansTransaction(cnx, idFacture, date, montant, mode, reference);
                cnx.commit();
                return id;
            } catch (SQLException | RegleMetierException | RuntimeException e) {
                cnx.rollback();
                throw e;
            }
        }
    }

    private int creerDansTransaction(Connection cnx, int idFacture, LocalDate date, BigDecimal montant,
            String mode, String reference)
            throws SQLException, RegleMetierException {

        // 1. Lock the invoice row: concurrent payments (or a cancellation) on it wait here
        String statut;
        BigDecimal ttc;
        LocalDate dateFacture;
        try (PreparedStatement ps = cnx.prepareStatement(
                "SELECT statut, montant_ttc, date_facture FROM FACTURE WITH (UPDLOCK, ROWLOCK) WHERE id_facture = ?")) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new RegleMetierException("Facture introuvable.");
                }
                statut = rs.getString("statut");
                ttc = rs.getBigDecimal("montant_ttc");
                dateFacture = rs.getDate("date_facture").toLocalDate();
            }
        }
        if ("ANNULEE".equals(statut)) {
            throw new RegleMetierException("Cette facture est annulée : aucun règlement n'est possible.");
        }

        // 2. Amount already paid, read AFTER the lock
        BigDecimal regle;
        try (PreparedStatement ps = cnx.prepareStatement(
                "SELECT COALESCE(SUM(montant), 0) FROM REGLEMENT WHERE id_facture = ?")) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                regle = rs.getBigDecimal(1);
            }
        }
        BigDecimal reste = ttc.subtract(regle);

        // 3. Business rules
        if (reste.signum() <= 0) {
            throw new RegleMetierException("Cette facture est déjà entièrement réglée.");
        }
        if (montant.signum() <= 0) {
            throw new RegleMetierException("Le montant doit être strictement positif.");
        }
        if (montant.stripTrailingZeros().scale() > 3) {
            throw new RegleMetierException("Le montant accepte 3 décimales au maximum.");
        }
        if (montant.compareTo(reste) > 0) {
            throw new RegleMetierException("Le montant dépasse le reste à payer ("
                    + reste.toPlainString() + ").");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new RegleMetierException("La date du règlement ne peut pas être dans le futur.");
        }
        if (date.isBefore(dateFacture)) {
            throw new RegleMetierException("La date du règlement ne peut pas précéder celle de la facture ("
                    + dateFacture + ").");
        }

        // 4. Insert the payment
        int idReglement;
        try (PreparedStatement ps = cnx.prepareStatement(
                "INSERT INTO REGLEMENT(date_reglement, montant, mode_reglement, reference, id_facture) "
                + "VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, java.sql.Date.valueOf(date));
            ps.setBigDecimal(2, montant.setScale(3, RoundingMode.HALF_UP));
            ps.setString(3, mode);
            ps.setString(4, reference.isEmpty() ? null : reference);
            ps.setInt(5, idFacture);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                idReglement = rs.getInt(1);
            }
        }

        // 5. New invoice status
        String nouveauStatut = regle.add(montant).compareTo(ttc) == 0 ? "REGLEE" : "PARTIELLEMENT_REGLEE";
        try (PreparedStatement ps = cnx.prepareStatement("UPDATE FACTURE SET statut = ? WHERE id_facture = ?")) {
            ps.setString(1, nouveauStatut);
            ps.setInt(2, idFacture);
            ps.executeUpdate();
        }
        return idReglement;
    }

    // ---------- reading ----------
    public List<Reglement> lister() throws SQLException {
        return charger(SELECT + "ORDER BY r.date_reglement DESC, r.id_reglement DESC", 0);
    }

    public List<Reglement> listerParFacture(int idFacture) throws SQLException {
        return charger(SELECT + "WHERE r.id_facture = ? ORDER BY r.date_reglement, r.id_reglement", idFacture);
    }

    // Payments of the invoices that contain at least one delivery line of this order
    public List<Reglement> listerParCommande(int idCommande) throws SQLException {
        return charger(SELECT
                + "WHERE EXISTS (SELECT 1 FROM LIGNE_FACTURE lf "
                + "  JOIN LIGNE_BL lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                + "  JOIN BON_LIVRAISON bl ON bl.id_bl = lb.id_bl "
                + "  WHERE lf.id_facture = f.id_facture AND bl.id_commande = ?) "
                + "ORDER BY r.date_reglement, r.id_reglement", idCommande);
    }

    // 'sql' is a fixed internal string; 'param' is bound only if the query has a placeholder
    private List<Reglement> charger(String sql, int param) throws SQLException {
        List<Reglement> liste = new ArrayList<>();
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (sql.contains("?")) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reglement r = new Reglement();
                    r.setIdReglement(rs.getInt("id_reglement"));
                    r.setIdFacture(rs.getInt("id_facture"));
                    r.setDateReglement(rs.getDate("date_reglement").toLocalDate());
                    r.setMontant(rs.getBigDecimal("montant"));
                    r.setModeReglement(rs.getString("mode_reglement"));
                    r.setReference(rs.getString("reference"));
                    r.setNumeroFacture(rs.getString("numero_facture"));
                    r.setNomClient(rs.getString("raison_sociale"));
                    liste.add(r);
                }
            }
        }
        return liste;
    }
}
