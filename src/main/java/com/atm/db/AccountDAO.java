package com.atm.db;

import com.atm.model.Account;

import java.sql.*;

/**
 * Data Access Object for the ACCOUNT table.
 *
 * Handles all balance operations (credit/debit) at the persistence layer.
 * The domain model Account.credit() / Account.debit() update the in-memory
 * object; this DAO persists the change to the DB.
 */
public class AccountDAO {

    private final Connection conn;

    public AccountDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    // ── Queries ──────────────────────────────────────────────────────────────

    /**
     * Returns the account for the given customer_id (the first / primary account).
     * Returns null if not found.
     */
    public Account findByCustomerId(int customerId) throws SQLException {
        String sql = "SELECT account_id, customer_id, balance FROM ACCOUNT " +
                     "WHERE customer_id = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Returns the account by its primary key (account_id).
     * Used during transfer to verify the target account exists.
     */
    public Account findById(int accountId) throws SQLException {
        String sql = "SELECT account_id, customer_id, balance FROM ACCOUNT WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // ── Updates ──────────────────────────────────────────────────────────────

    /**
     * Persists the current in-memory balance of an Account to the DB.
     * Call this after calling account.credit() or account.debit().
     */
    public void updateBalance(Account account) throws SQLException {
        String sql = "UPDATE ACCOUNT SET balance = ? WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, account.getBalance());
            ps.setInt(2, account.getAccountId());
            ps.executeUpdate();
        }
    }

    /**
     * Credits the given amount directly in the DB without loading the object.
     * Useful as part of an atomic transfer (source debit + target credit).
     */
    public void creditById(int accountId, double amount) throws SQLException {
        String sql = "UPDATE ACCOUNT SET balance = balance + ? WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }

    /**
     * Debits the given amount directly in the DB without loading the object.
     * Useful as part of an atomic transfer (source debit + target credit).
     */
    public void debitById(int accountId, double amount) throws SQLException {
        String sql = "UPDATE ACCOUNT SET balance = balance - ? WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }

    // ── Mapping ──────────────────────────────────────────────────────────────

    private Account mapRow(ResultSet rs) throws SQLException {
        return new Account(
                rs.getInt("account_id"),
                rs.getInt("customer_id"),
                rs.getDouble("balance")
        );
    }
}
