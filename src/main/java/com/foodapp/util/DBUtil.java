package com.foodapp.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Creates JDBC connections. Settings come from db.properties or environment variables. */
public class DBUtil {
    private static final Properties P = new Properties();
    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) P.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    public static String prop(String key) { return P.getProperty(key); }

    /** Reads a numeric setting from db.properties, or returns the default. */
    public static double num(String key, double def) {
        try { return Double.parseDouble(P.getProperty(key).trim()); } catch (Exception e) { return def; }
    }

    public static Connection getConnection() throws SQLException {
        String url = env("DB_URL", P.getProperty("db.url"));
        String user = env("DB_USER", P.getProperty("db.user"));
        String pass = env("DB_PASS", P.getProperty("db.pass"));
        return DriverManager.getConnection(url, user, pass);
    }
    private static String env(String k, String d) {
        String v = System.getenv(k);
        return (v == null || v.isBlank()) ? d : v;
    }
}