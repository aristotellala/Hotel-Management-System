package com.hotel.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
public final class DatabaseConnection {
    private static Connection connection;

    private static final String SERVER_NAME = "localhost";
    private static final int PORT = 1433;
    private static final String DATABASE_NAME = "HotelDBSys";
    private static final String USERNAME = "administrator";
    private static final String PASSWORD = "admin123";

    private DatabaseConnection() {
    }


    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {

            String connectionUrl = String.format(
                    "jdbc:sqlserver://%s:%d;database=%s;user=%s;password=%s;encrypt=false;loginTimeout=30;",
                    SERVER_NAME, PORT, DATABASE_NAME, USERNAME, PASSWORD);
            connection = DriverManager.getConnection(connectionUrl);
        }
        return connection;
    }
}

 */



public final class DatabaseConnection {

    private static Connection connection;

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=HotelDBSys;encrypt=false;loginTimeout=30;";
    private static final String USER = "administrator";
    private static final String PASSWORD = "admin123";

    private DatabaseConnection() {}

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {

                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("SQL Server JDBC Driver not found!", e);
            }
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }
}
