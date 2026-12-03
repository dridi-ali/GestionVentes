package dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnexion {

    // Connection parameters are read ONCE from db.properties (src/java/db.properties,
    // copied to WEB-INF/classes when the project is built). Nothing is hard-coded here.
    private static final String URL;
    private static final String USER;
    private static final String PASS;

    static {
        Properties p = new Properties();
        try (InputStream in = DBConnexion.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("Fichier db.properties introuvable dans le classpath");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de db.properties impossible", e);
        }
        URL = "jdbc:sqlserver://" + p.getProperty("db.serveur", "localhost")
                + ":" + p.getProperty("db.port", "1433")
                + ";databaseName=" + p.getProperty("db.base", "GestionVentes")
                + ";encrypt=true;trustServerCertificate=true";
        USER = p.getProperty("db.utilisateur");
        PASS = p.getProperty("db.motDePasse");
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver SQL Server introuvable", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
