package lk.ijse.lsgmanagementsystem.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    final String DB_URL = "jdbc:mysql://localhost:3306/lsgsystem";
    final String DB_USERNAME = "root";
    final String DB_PASSWORD = "ijse@123";
    private static DBConnection dbconn;
    private Connection conn;

    private DBConnection() throws SQLException {
        conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }

    public static DBConnection getInstance() throws SQLException {
        if (dbconn == null) {
            dbconn = new DBConnection();
        }
        return dbconn;
    }

    public Connection getconnection() throws SQLException {

        return conn;

    }

}
