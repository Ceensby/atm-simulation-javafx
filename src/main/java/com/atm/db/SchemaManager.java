package com.atm.db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the database schema (DDL) and seeds initial demo data.
 *
 * Schema follows the ER diagram exactly:
 *   CUSTOMER          — card_number, pin_code, failed_login_attempts
 *   ACCOUNT           — account_id, customer_id (FK), balance
 *   ATM_MACHINE       — atm_id, available_cash
 *   TRANSACTION_LOG   — source + optional target account FK, type, amount, timestamp
 *
 * Note on class-diagram vs ER-diagram discrepancy:
 *   The class diagram places 'pin' and 'failedAttempts' on Account, but the ER
 *   diagram (which governs persistence) places pin_code and failed_login_attempts
 *   on CUSTOMER and balance on ACCOUNT.  Resolution: DB schema follows the ER
 *   diagram; DAOs map each row into the correct domain object so the rest of the
 *   architecture stays consistent. See CustomerDAO and AccountDAO.
 */
public class SchemaManager {

    private SchemaManager() { /* utility class — no instances */ }

    // ── DDL ─────────────────────────────────────────────────────────────────

    private static final String CREATE_CUSTOMER = """
            CREATE TABLE IF NOT EXISTS CUSTOMER (
                customer_id          INTEGER PRIMARY KEY AUTOINCREMENT,
                card_number          TEXT    NOT NULL UNIQUE,
                pin_code             TEXT    NOT NULL,
                failed_login_attempts INTEGER NOT NULL DEFAULT 0
            );
            """;

    private static final String CREATE_ACCOUNT = """
            CREATE TABLE IF NOT EXISTS ACCOUNT (
                account_id  INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_id INTEGER NOT NULL,
                balance     DECIMAL NOT NULL DEFAULT 0,
                FOREIGN KEY (customer_id) REFERENCES CUSTOMER(customer_id)
            );
            """;

    private static final String CREATE_ATM_MACHINE = """
            CREATE TABLE IF NOT EXISTS ATM_MACHINE (
                atm_id         INTEGER PRIMARY KEY AUTOINCREMENT,
                available_cash DECIMAL NOT NULL DEFAULT 0
            );
            """;

    private static final String CREATE_TRANSACTION_LOG = """
            CREATE TABLE IF NOT EXISTS TRANSACTION_LOG (
                transaction_id    INTEGER PRIMARY KEY AUTOINCREMENT,
                source_account_id INTEGER NOT NULL,
                target_account_reference VARCHAR(255),
                transaction_type  VARCHAR(30) NOT NULL,
                amount            DECIMAL NOT NULL,
                created_at        TIMESTAMP DEFAULT (datetime('now')),
                FOREIGN KEY (source_account_id) REFERENCES ACCOUNT(account_id)
            );
            """;

    // ── Seed data ────────────────────────────────────────────────────────────

    /** Seed only if tables are empty — prevents duplicate rows on restart. */
    private static final String COUNT_CUSTOMERS = "SELECT COUNT(*) FROM CUSTOMER;";

    /**
     * Demo credentials (printed to console on first run):
     *
     *   Customer 1 — Card: 1234567890123456  PIN: 1111  Account: ACC-001  Balance: $5,000
     *   Customer 2 — Card: 9876543210987654  PIN: 2222  Account: ACC-002  Balance: $2,500
     *   ATM Machine — available_cash: $50,000
     */
    private static final String SEED_CUSTOMERS = """
            INSERT INTO CUSTOMER (card_number, pin_code, failed_login_attempts) VALUES
                ('1234567890123456', '1111', 0),
                ('9876543210987654', '2222', 0);
            """;

    private static final String SEED_ACCOUNTS = """
            INSERT INTO ACCOUNT (customer_id, balance) VALUES
                (1, 5000.00),
                (2, 2500.00);
            """;

    private static final String SEED_ATM = """
            INSERT INTO ATM_MACHINE (available_cash) VALUES (50000.00);
            """;

    // ── Public API ───────────────────────────────────────────────────────────

    /** Creates all tables (idempotent — IF NOT EXISTS guards). */
    public static void createSchema(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute(CREATE_CUSTOMER);
            st.execute(CREATE_ACCOUNT);
            st.execute(CREATE_ATM_MACHINE);
            st.execute(CREATE_TRANSACTION_LOG);
        }
    }

    /**
     * Inserts demo rows only when the CUSTOMER table is empty.
     * Safe to call on every application start.
     */
    public static void seedData(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(COUNT_CUSTOMERS)) {

            if (rs.next() && rs.getInt(1) == 0) {
                try (Statement ins = conn.createStatement()) {
                    ins.execute(SEED_CUSTOMERS);
                    ins.execute(SEED_ACCOUNTS);
                    ins.execute(SEED_ATM);
                }
                printDemoCredentials();
            }
        }
    }

    private static void printDemoCredentials() {
        System.out.println("""
                ╔══════════════════════════════════════════════════════╗
                ║          ATM Simulation — Demo Login Credentials     ║
                ╠══════════════════════════════════════════════════════╣
                ║  Customer 1                                          ║
                ║    Card Number : 1234567890123456                    ║
                ║    PIN         : 1111                                ║
                ║    Balance     : $5,000.00                           ║
                ╠══════════════════════════════════════════════════════╣
                ║  Customer 2                                          ║
                ║    Card Number : 9876543210987654                    ║
                ║    PIN         : 2222                                ║
                ║    Balance     : $2,500.00                           ║
                ╠══════════════════════════════════════════════════════╣
                ║  ATM Available Cash : $50,000.00                     ║
                ╚══════════════════════════════════════════════════════╝
                """);
    }
}
