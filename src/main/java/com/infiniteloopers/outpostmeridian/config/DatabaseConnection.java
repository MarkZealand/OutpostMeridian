package com.infiniteloopers.outpostmeridian.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL  = getEnv("DB_URL", "jdbc:mysql://localhost:3306/meridian");
    private static final String USER = getEnv("DB_USER", "root");
    private static final String PASS = getEnv("DB_PASS", "");


    private static String getEnv(String key, String fallback) {
        String value = System.getenv(key);
        return value != null ? value : fallback;
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "MySQL JDBC driver ikke fundet: " + e.getMessage());
        }
    }

    public Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

}