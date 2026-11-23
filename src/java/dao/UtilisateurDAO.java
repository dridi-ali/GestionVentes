package dao;

import beans.Utilisateur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    private static final String COLONNES = "id_utilisateur, nom, prenom, email, role, actif";

    // Returns the user if email + password hash match and the account is active, otherwise null
    public Utilisateur authentifier(String email, String motDePasseHash) throws SQLException {
        String sql = "SELECT " + COLONNES + " FROM UTILISATEUR "
                + "WHERE email = ? AND mot_de_passe = ? AND actif = 1";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, motDePasseHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Utilisateur> lister() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT " + COLONNES + " FROM UTILISATEUR ORDER BY nom, prenom";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(map(rs));
            }
        }
        return liste;
    }

    // The password is never read here
    public Utilisateur trouver(int id) throws SQLException {
        String sql = "SELECT " + COLONNES + " FROM UTILISATEUR WHERE id_utilisateur = ?";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    // true if another account (id different from idExclu) already uses this email
    public boolean emailExiste(String email, int idExclu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM UTILISATEUR WHERE email = ? AND id_utilisateur <> ?";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void ajouter(Utilisateur u, String motDePasseHash) throws SQLException {
        String sql = "INSERT INTO UTILISATEUR(nom,prenom,email,mot_de_passe,role,actif) VALUES (?,?,?,?,?,1)";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, motDePasseHash);
            ps.setString(5, u.getRole());
            ps.executeUpdate();
        }
    }

    // motDePasseHash == null -> the password is left unchanged
    public void modifier(Utilisateur u, String motDePasseHash) throws SQLException {
        String sql = (motDePasseHash == null)
                ? "UPDATE UTILISATEUR SET nom=?, prenom=?, email=?, role=? WHERE id_utilisateur=?"
                : "UPDATE UTILISATEUR SET nom=?, prenom=?, email=?, role=?, mot_de_passe=? WHERE id_utilisateur=?";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getRole());
            if (motDePasseHash == null) {
                ps.setInt(5, u.getIdUtilisateur());
            } else {
                ps.setString(5, motDePasseHash);
                ps.setInt(6, u.getIdUtilisateur());
            }
            ps.executeUpdate();
        }
    }

    public void changerActif(int id, boolean actif) throws SQLException {
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement("UPDATE UTILISATEUR SET actif = ? WHERE id_utilisateur = ?")) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setIdUtilisateur(rs.getInt("id_utilisateur"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setRole(rs.getString("role"));
        u.setActif(rs.getBoolean("actif"));
        return u;
    }
}
