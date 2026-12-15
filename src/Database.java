/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
import java.sql.*;

public class Database {
    private static final String HOST = "localhost:3306";
    private static final String DB   = "ip_management";
    private static final String URL  = "jdbc:mysql://" + HOST + "/" + DB + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String SERVER = "jdbc:mysql://" + HOST + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USER = "root";
    // Password is read from the MYSQL_PASS environment variable when present,
    // otherwise the local development password is used.
    private static final String PASS = System.getenv().getOrDefault("MYSQL_PASS", "123123");

    public static Connection getConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /** Connection to the MySQL server itself (no database selected). */
    public static Connection getServerConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(SERVER, USER, PASS);
    }

    private static void loadDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {}
    }
}
