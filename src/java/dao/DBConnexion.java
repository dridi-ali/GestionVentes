package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnexion {
    // Connection parameters in ONE place only
    private static final String HOST = "localhost";
    private static final String PORT = "1433";
    private static final String DB   = "GestionVentes";
    private static final String USER = "sa";
    private static final String PASS = "Alidridi1948";

    private static final String URL = "jdbc:sqlserver://" + HOST + ":" + PORT
            + ";databaseName=" + DB + ";encrypt=true;trustServerCertificate=true";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver SQL Server introuvable", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}