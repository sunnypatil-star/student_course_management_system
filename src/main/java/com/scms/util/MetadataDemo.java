package com.scms.util;

import com.scms.config.DBConfig;

import java.sql.*;

/**
 * Demonstrates DatabaseMetaData and ResultSetMetaData.
 */
public class MetadataDemo {

    // =========================================================================
    // DATABASE METADATA
    // =========================================================================
    public static void showDatabaseMetadata() throws Exception {
        try (Connection con = DBConfig.getConnection()) {
            DatabaseMetaData meta = con.getMetaData();

            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║        DATABASE METADATA             ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.printf("  DB Product   : %s%n", meta.getDatabaseProductName());
            System.out.printf("  DB Version   : %s%n", meta.getDatabaseProductVersion());
            System.out.printf("  Driver Name  : %s%n", meta.getDriverName());
            System.out.printf("  Driver Ver   : %s%n", meta.getDriverVersion());
            System.out.printf("  JDBC Version : %d.%d%n", meta.getJDBCMajorVersion(), meta.getJDBCMinorVersion());
            System.out.printf("  URL          : %s%n", meta.getURL());
            System.out.printf("  Username     : %s%n", meta.getUserName());
            System.out.printf("  Max Conn     : %d%n", meta.getMaxConnections());
            System.out.printf("  Transactions : %s%n", meta.supportsTransactions());

            System.out.println("\n  ── Tables in 'studentdb' ──────────");
            ResultSet tables = meta.getTables(null, "public", "%", new String[]{"TABLE"});
            while (tables.next()) {
                System.out.printf("  Table: %-25s Type: %s%n",
                        tables.getString("TABLE_NAME"),
                        tables.getString("TABLE_TYPE"));
            }
        }
    }

    // =========================================================================
    // RESULTSET METADATA (dynamic column discovery)
    // =========================================================================
    public static void showResultSetMetadata() throws Exception {
        try (Connection con = DBConfig.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                "SELECT s.id, s.name, s.email, s.dob, " +
                "       COUNT(e.id) AS enrolled_courses " +
                "FROM students s " +
                "LEFT JOIN enrollments e ON e.student_id = s.id " +
                "GROUP BY s.id, s.name, s.email, s.dob " +
                "ORDER BY s.id")) {

            ResultSetMetaData rsMeta = rs.getMetaData();
            int cols = rsMeta.getColumnCount();

            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║       RESULTSET METADATA             ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.printf("  Total Columns: %d%n%n", cols);

            // Print column schema
            System.out.printf("  %-5s %-25s %-15s %-10s %-10s%n",
                    "Col#", "Column Name", "Type Name", "Precision", "Nullable");
            System.out.println("  " + "─".repeat(70));
            for (int i = 1; i <= cols; i++) {
                System.out.printf("  %-5d %-25s %-15s %-10d %-10s%n",
                        i,
                        rsMeta.getColumnLabel(i),
                        rsMeta.getColumnTypeName(i),
                        rsMeta.getPrecision(i),
                        rsMeta.isNullable(i) == ResultSetMetaData.columnNullable ? "YES" : "NO");
            }

            // Print data rows dynamically (no hardcoded column names)
            System.out.println("\n  ── Data (dynamically rendered) ────");
            StringBuilder header = new StringBuilder("  |");
            StringBuilder sep    = new StringBuilder("  +");
            for (int i = 1; i <= cols; i++) {
                header.append(String.format(" %-20s |", rsMeta.getColumnLabel(i)));
                sep.append("─".repeat(22) + "+");
            }
            System.out.println(sep);
            System.out.println(header);
            System.out.println(sep);
            while (rs.next()) {
                StringBuilder row = new StringBuilder("  |");
                for (int i = 1; i <= cols; i++) {
                    String val = rs.getString(i);
                    row.append(String.format(" %-20s |", val != null ? val : "NULL"));
                }
                System.out.println(row);
            }
            System.out.println(sep);
        }
    }

    // =========================================================================
    // CONNECTION POOL COMPARISON
    // =========================================================================
    public static void comparePooling() throws Exception {
        int iterations = 20;

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║    CONNECTION POOLING COMPARISON     ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.printf("  Running %d connection cycles...%n%n", iterations);

        // WITHOUT pooling
        long start = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            try (Connection con = DBConfig.connectMethod1();
                 Statement stmt = con.createStatement()) {
                stmt.executeQuery("SELECT 1");
            }
        }
        long withoutPoolMs = System.currentTimeMillis() - start;

        // WITH pooling (HikariCP)
        DBConfig.initPool();
        start = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            try (Connection con = DBConfig.getPooledConnection();
                 Statement stmt = con.createStatement()) {
                stmt.executeQuery("SELECT 1");
            }
        }
        long withPoolMs = System.currentTimeMillis() - start;

        System.out.printf("  %-30s %6d ms%n", "Without pooling (DriverManager):", withoutPoolMs);
        System.out.printf("  %-30s %6d ms%n", "With pooling (HikariCP):",        withPoolMs);
        System.out.printf("  %-30s %6.1fx faster%n", "Speedup:",
                withoutPoolMs > 0 ? (double) withoutPoolMs / withPoolMs : 0);
    }
}
