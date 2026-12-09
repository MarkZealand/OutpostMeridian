package com.infiniteloopers.outpostmeridian.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//Klasse med konstante indstillinger for databaseforbindelse, samt get() Connection metoden der opretter forbindelsen.
//Vi anvender også try/catch til at fange eventuelle fejl, hvis database driveren ikke kan køres/findes.

public class DatabaseConnection {

    private static final String URL  = getEnv("DB_URL", "jdbc:mysql://localhost:3306/meridian");
    private static final String USER = getEnv("DB_USER", "root");
    private static final String PASS = getEnv("DB_PASS", "fanatic");


    private static String getEnv(String key, String fallback) {
        String value = System.getenv(key);
        if (value != null) {
            return value;
        }
        return fallback;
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