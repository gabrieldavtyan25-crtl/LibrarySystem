package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection
{
    public Connection getConnection() throws SQLException
    {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        Connection connection = DriverManager.getConnection(url, user, password);

        return connection;
    }
}