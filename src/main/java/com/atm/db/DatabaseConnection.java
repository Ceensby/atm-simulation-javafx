package com.atm.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * PATTERN: Singleton — DatabaseConnection
 * Reason: The entire application must share a single SQLite connection to the
 * same atm.db file; multiple connections to a file-based SQLite DB cause
 * locking issues and waste resources. A singleton guarantees exactly one
 * connection instance for the lifetime of the JVM process.
 *
 * The DB file (atm.db) is created automatically in the working directory on
 * first run — no manual setup required.
 */
public class DatabaseConnection {

    // ── Singleton instance ──────────────────────────────────────────────────
    private static DatabaseConnection instance;

    private final Connection connection;

    /** SQLite JDBC URL — file is created next to the working directory */
    private static final String DB_URL = "jdbc:sqlite:atm.db";

    // ── Private constructor: opens connection, creates schema, seeds data ───
    private DatabaseConnection() throws SQLException {
        connection = DriverManager.getConnection(DB_URL);
        // Enable foreign key enforcement (SQLite disables it by default)
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        SchemaManager.createSchema(connection);
        SchemaManager.seedData(connection);
    }

    /**
     * Returns the single DatabaseConnection instance.
     * Thread-safe via synchronized (sufficient for a single-user ATM desktop app).
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            try {
                instance = new DatabaseConnection();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to initialise the database: " + e.getMessage(), e);
            }
        }
        return instance;
    }

    /** Returns the raw JDBC connection for use by DAOs. */
    public Connection getConnection() {
        return connection;
    }

    /** Closes the connection cleanly on application shutdown. */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Warning: could not close DB connection — " + e.getMessage());
        }
    }
}
