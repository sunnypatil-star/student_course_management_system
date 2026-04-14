package com.scms.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Demonstrates 3 JDBC connection methods + HikariCP connection pooling.
 */
public class DBConfig {

    // ── Shared constants ──────────────────────────────────────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "5432";
    private static final String DB_NAME  = "studentdb";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "root";
    private static final String BASE_URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB_NAME;

    // ── Singleton pool ────────────────────────────────────────────────────────
    private static HikariDataSource dataSource;

    // =========================================================================
    // METHOD 1: URL + explicit username/password
    // =========================================================================
    public static Connection connectMethod1() throws Exception {
        Class.forName("org.postgresql.Driver");
        System.out.println("[Method 1] Connecting via URL + username/password");
        return DriverManager.getConnection(BASE_URL, USER, PASSWORD);
    }

    // =========================================================================
    // METHOD 2: Single JDBC URL with credentials embedded
    // =========================================================================
    public static Connection connectMethod2() throws Exception {
        String url = BASE_URL + "?user=" + USER + "&password=" + PASSWORD;
        System.out.println("[Method 2] Connecting via single JDBC URL");
        return DriverManager.getConnection(url);
    }

    // =========================================================================
    // METHOD 3: JDBC URL + Properties object
    // =========================================================================
    public static Connection connectMethod3() throws Exception {
        Properties props = new Properties();
        props.setProperty("user", USER);
        props.setProperty("password", PASSWORD);
        props.setProperty("ssl", "false");
        props.setProperty("ApplicationName", "SCMS");
        System.out.println("[Method 3] Connecting via JDBC URL + Properties");
        return DriverManager.getConnection(BASE_URL, props);
    }

    // =========================================================================
    // CONNECTION POOLING: HikariCP
    // =========================================================================
    public static synchronized void initPool() {
        if (dataSource != null) return;

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(BASE_URL);
        config.setUsername(USER);
        config.setPassword(PASSWORD);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30_000);
        config.setIdleTimeout(600_000);
        config.setMaxLifetime(1_800_000);
        config.setPoolName("SCMS-Pool");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");

        dataSource = new HikariDataSource(config);
        System.out.println("[Pool] HikariCP initialized - max size: " + config.getMaximumPoolSize());
    }

    /** Returns a pooled connection (preferred for all DAO usage). */
    public static Connection getPooledConnection() throws Exception {
        if (dataSource == null) initPool();
        return dataSource.getConnection();
    }

    /** Default connection used by DAOs. */
    public static Connection getConnection() throws Exception {
        return getPooledConnection();
    }

    public static void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("[Pool] HikariCP shut down.");
        }
    }

    // =========================================================================
    // PROPERTIES FILE based connection (bonus)
    // =========================================================================
    public static Connection connectFromProperties() throws Exception {
        Properties props = new Properties();
        try (InputStream in = DBConfig.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            props.load(in);
        }
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String pass = props.getProperty("db.password");
        System.out.println("[Props] Connecting via properties file");
        return DriverManager.getConnection(url, user, pass);
    }
}
