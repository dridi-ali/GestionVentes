package dao;

import beans.Indicateurs;
import java.sql.*;

public class StatistiquesDAO {

    public Indicateurs calculer() throws SQLException {
        Indicateurs i = new Indicateurs();
        try (Connection cnx = DBConnexion.getConnection()) {

            // Orders (cancelled ones excluded) and the ones still to deliver
            try (PreparedStatement ps = cnx.prepareStatement(
                    "SELECT COUNT(*), "
                    + "COALESCE(SUM(CASE WHEN statut IN ('VALIDEE','PARTIELLEMENT_LIVREE') THEN 1 ELSE 0 END), 0) "
                    + "FROM COMMANDE WHERE statut <> 'ANNULEE'"); ResultSet rs = ps.executeQuery()) {
                rs.next();
                i.setNbCommandes(rs.getInt(1));
                i.setNbCommandesALivrer(rs.getInt(2));
            }

            // Sales = TTC of the invoices that are not cancelled
            try (PreparedStatement ps = cnx.prepareStatement(
                    "SELECT COALESCE(SUM(montant_ttc), 0) FROM FACTURE WHERE statut <> 'ANNULEE'"); ResultSet rs = ps.executeQuery()) {
                rs.next();
                i.setVentesTtc(rs.getBigDecimal(1));
            }

            // Unpaid invoices: count and remaining amount
            try (PreparedStatement ps = cnx.prepareStatement(
                    "SELECT COUNT(*), COALESCE(SUM(f.montant_ttc - COALESCE(r.regle, 0)), 0) "
                    + "FROM FACTURE f "
                    + "LEFT JOIN (SELECT id_facture, SUM(montant) AS regle FROM REGLEMENT GROUP BY id_facture) r "
                    + "  ON r.id_facture = f.id_facture "
                    + "WHERE f.statut IN ('NON_REGLEE','PARTIELLEMENT_REGLEE')"); ResultSet rs = ps.executeQuery()) {
                rs.next();
                i.setNbFacturesImpayees(rs.getInt(1));
                i.setResteAPayer(rs.getBigDecimal(2));
            }

            // Payments recorded
            try (PreparedStatement ps = cnx.prepareStatement(
                    "SELECT COUNT(*), COALESCE(SUM(montant), 0) FROM REGLEMENT"); ResultSet rs = ps.executeQuery()) {
                rs.next();
                i.setNbReglements(rs.getInt(1));
                i.setTotalReglements(rs.getBigDecimal(2));
            }
        }
        return i;
    }
}
