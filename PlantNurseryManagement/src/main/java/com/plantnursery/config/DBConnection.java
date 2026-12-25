package com.plantnursery.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Reusable JDBC connection manager for MySQL (plant_nursery_db).
 * Reads defaults from application.properties and supports DB_URL, DB_USER, DB_PASSWORD env overrides.
 */
public final class DBConnection {

    private static final Properties PROPS = new Properties();
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/plant_nursery_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";

    static {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load application.properties: " + e.getMessage());
        }
    }

    private DBConnection() {
    }

    public static String getUrl() {
        String env = System.getenv("DB_URL");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return PROPS.getProperty("db.url", DEFAULT_URL).trim();
    }

    public static String getUser() {
        String env = System.getenv("DB_USER");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return PROPS.getProperty("db.user", "root").trim();
    }

    public static String getPassword() {
        String env = System.getenv("DB_PASSWORD");
        if (env != null) {
            return env;
        }
        return PROPS.getProperty("db.password", "");
    }

    /**
     * Opens a new JDBC Connection to plant_nursery_db.
     * Callers should use try-with-resources to ensure prompt cleanup.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getUrl(), getUser(), getPassword());
    }

    /**
     * Checks whether the database is reachable and responds to validation.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }

    public static int getDefaultLowStockThreshold() {
        String val = PROPS.getProperty("inventory.low_stock_threshold", "8");
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return 8;
        }
    }
}
