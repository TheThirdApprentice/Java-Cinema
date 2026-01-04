package com.cinema.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnection {

    private static HikariDataSource dataSource;

    static {
        try {
            HikariConfig config = new HikariConfig();

            config.setJdbcUrl("jdbc:mysql://localhost:3306/cinema_booking");
            config.setUsername("root");
            config.setPassword("WM@2100kal#");

            config.setMaximumPoolSize(10);          // Maximum 10 connections
            config.setMinimumIdle(2);               // Keep at least 2 idle connections
            config.setConnectionTimeout(30000);      // 30 seconds timeout
            config.setIdleTimeout(600000);           // 10 minutes idle timeout
            config.setMaxLifetime(1800000);          // 30 minutes max lifetime

            // Performance optimizations
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");

            // Pool name for monitoring
            config.setPoolName("CinemaBookingPool");

            // Create the data source
            dataSource = new HikariDataSource(config);

            System.out.println("✅ HikariCP Connection Pool initialized successfully!");

        } catch (Exception e) {
            System.err.println("❌ Failed to initialize HikariCP Connection Pool!");
            e.printStackTrace();
        }
    }

    /**
     * Get a connection from the pool
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("DataSource is not initialized!");
        }
        return dataSource.getConnection();
    }

    /**
     * Close the connection pool (call when application shuts down)
     */
    public static void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("✅ HikariCP Connection Pool closed.");
        }
    }

    /**
     * Get pool statistics (for monitoring)
     */
    public static void printPoolStats() {
        if (dataSource != null) {
            System.out.println("=== HikariCP Pool Statistics ===");
            System.out.println("Active Connections: " +
                    (dataSource.getHikariPoolMXBean().getActiveConnections()));
            System.out.println("Idle Connections: " +
                    (dataSource.getHikariPoolMXBean().getIdleConnections()));
            System.out.println("Total Connections: " +
                    (dataSource.getHikariPoolMXBean().getTotalConnections()));
            System.out.println("Threads Awaiting Connection: " +
                    (dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection()));
            System.out.println("================================");
        }
    }
}