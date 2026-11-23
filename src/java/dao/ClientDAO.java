package dao;

import beans.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public List<Client> lister(String recherche) throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM CLIENT WHERE actif = 1 AND raison_sociale LIKE ? ORDER BY raison_sociale";
        // try-with-resources closes Connection, PreparedStatement and ResultSet automatically
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + (recherche == null ? "" : recherche) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
        }
        return liste;
    }

    public Client trouver(int id) throws SQLException {
        String sql = "SELECT * FROM CLIENT WHERE id_client = ?";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void ajouter(Client c) throws SQLException {
        String sql = "INSERT INTO CLIENT(raison_sociale,adresse,telephone,email,identifiant_fiscal) VALUES (?,?,?,?,?)";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, c.getRaisonSociale());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getTelephone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getIdentifiantFiscal());
            ps.executeUpdate();
        }
    }

    public void modifier(Client c) throws SQLException {
        String sql = "UPDATE CLIENT SET raison_sociale=?,adresse=?,telephone=?,email=?,identifiant_fiscal=? WHERE id_client=?";
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, c.getRaisonSociale());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getTelephone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getIdentifiantFiscal());
            ps.setInt(6, c.getIdClient());
            ps.executeUpdate();
        }
    }

    // Soft delete: keeps the commercial history intact (project section 4.1)
    public void desactiver(int id) throws SQLException {
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement("UPDATE CLIENT SET actif = 0 WHERE id_client = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Client map(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setIdClient(rs.getInt("id_client"));
        c.setRaisonSociale(rs.getString("raison_sociale"));
        c.setAdresse(rs.getString("adresse"));
        c.setTelephone(rs.getString("telephone"));
        c.setEmail(rs.getString("email"));
        c.setIdentifiantFiscal(rs.getString("identifiant_fiscal"));
        c.setActif(rs.getBoolean("actif"));
        return c;
    }

    public List<Client> listerTous() throws SQLException {
        List<Client> liste = new ArrayList<>();
        try (Connection cnx = DBConnexion.getConnection(); PreparedStatement ps = cnx.prepareStatement("SELECT * FROM CLIENT ORDER BY raison_sociale"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(map(rs));
            }
        }
        return liste;
    }
}
