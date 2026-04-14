package com.scms;

import com.scms.config.DBConfig;
import com.scms.ui.AdminMenu;
import com.scms.ui.StudentMenu;
import com.scms.util.ConsoleHelper;

public class Main {

    public static void main(String[] args) {
        printBanner();

        // Initialize connection pool at startup
        DBConfig.initPool();

        // Add shutdown hook to close pool gracefully
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DBConfig.closePool();
            System.out.println("\n  Goodbye!");
        }));

        AdminMenu   adminMenu   = new AdminMenu();
        StudentMenu studentMenu = new StudentMenu();

        while (true) {
            ConsoleHelper.header("STUDENT COURSE MANAGEMENT SYSTEM");
            System.out.println("  1. Admin Portal");
            System.out.println("  2. Student Portal");
            System.out.println("  0. Exit");

            String choice = ConsoleHelper.prompt("\n  Select role: ");
            switch (choice) {
                case "1" -> adminMenu.show();
                case "2" -> studentMenu.show();
                case "0" -> System.exit(0);
                default  -> ConsoleHelper.error("Invalid option. Enter 1, 2, or 0.");
            }
        }
    }

    private static void printBanner() {
        System.out.println("""
            \n
            ╔══════════════════════════════════════════════════════╗
            ║      STUDENT COURSE MANAGEMENT SYSTEM (SCMS)        ║
            ║           Java + PostgreSQL (JDBC)                   ║
            ╚══════════════════════════════════════════════════════╝
            """);
    }
}
