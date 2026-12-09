package com.nhaxe.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/quan_ly_nha_xe?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";

    private static String url = DEFAULT_URL;
    private static String user = DEFAULT_USER;
    private static String password = DEFAULT_PASSWORD;

    static {
        loadConfig();
    }

    private DBConnection() {
    }

    private static void loadConfig() {
        try (InputStream is = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                url = props.getProperty("db.url", DEFAULT_URL).trim();
                user = props.getProperty("db.user", DEFAULT_USER).trim();
                password = props.getProperty("db.password", DEFAULT_PASSWORD);
            }
        } catch (IOException e) {
            // Keep default connection settings if optional db.properties cannot be read
        }

        String envUrl = System.getenv("DB_URL");
        String envUser = System.getenv("DB_USER");
        String envPassword = System.getenv("DB_PASSWORD");
        if (envUrl != null && !envUrl.isBlank()) {
            url = envUrl.trim();
        }
        if (envUser != null && !envUser.isBlank()) {
            user = envUser.trim();
        }
        if (envPassword != null) {
            password = envPassword;
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
