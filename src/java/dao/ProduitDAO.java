package dao;

import beans.Produit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {

    // Search by reference OR designation (SQL Server's default collation ignores case)
    public List<Produit> lister(String recherche) throws SQLException {
        List<Produit> liste = new ArrayList<>();
        String sql = "SELECT * FROM PRODUIT WHERE reference LIKE ? OR designation LIKE ? ORDER BY reference";
        String motif = "%" + (recherche == null ? "" : recherche.trim()) + "%";
        try (Connection cnx = DBConnexion.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
        }
        return liste;
    }

    public Produit trouver(int id) throws SQLException {
        try (Connection cnx = DBConnexion.getConnection();
             PreparedStatement ps = cnx.prepareStatement("SELECT * FROM PRODUIT WHERE id_produit = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    // true if another product (id different from idExclu) already uses this reference
    public boolean referenceExiste(String reference, int idExclu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM PRODUIT WHERE reference = ? AND id_produit <> ?";
        try (Connection cnx = DBConnexion.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, reference);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void ajouter(Produit p) throws SQLException {
        String sql = "INSERT INTO PRODUIT(reference,designation,prix_ht,taux_tva,quantite_stock,actif) VALUES (?,?,?,?,?,?)";
        try (Connection cnx = DBConnexion.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, p.getReference());
            ps.setString(2, p.getDesignation());
            ps.setBigDecimal(3, p.getPrixHt());
            ps.setBigDecimal(4, p.getTauxTva());
            ps.setInt(5, p.getQuantiteStock());
            ps.setBoolean(6, p.isActif());
            ps.executeUpdate();
        }
    }

    public void modifier(Produit p) throws SQLException {
        String sql = "UPDATE PRODUIT SET reference=?,designation=?,prix_ht=?,taux_tva=?,quantite_stock=?,actif=? WHERE id_produit=?";
        try (Connection cnx = DBConnexion.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, p.getReference());
            ps.setString(2, p.getDesignation());
            ps.setBigDecimal(3, p.getPrixHt());
            ps.setBigDecimal(4, p.getTauxTva());
            ps.setInt(5, p.getQuantiteStock());
            ps.setBoolean(6, p.isActif());
            ps.setInt(7, p.getIdProduit());
            ps.executeUpdate();
        }
    }

    private Produit map(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setIdProduit(rs.getInt("id_produit"));
        p.setReference(rs.getString("reference"));
        p.setDesignation(rs.getString("designation"));
        p.setPrixHt(rs.getBigDecimal("prix_ht"));
        p.setTauxTva(rs.getBigDecimal("taux_tva"));
        p.setQuantiteStock(rs.getInt("quantite_stock"));
        p.setActif(rs.getBoolean("actif"));
        return p;
    }
}