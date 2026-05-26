package com.atm.db;

import com.atm.model.Customer;

import java.sql.*;

/**
 * Data Access Object for the CUSTOMER table.
 *
 * Maps DB rows ↔ Customer domain objects. Authentication logic (PIN
 * validation, failed-attempt counting, locking) is driven through this DAO
 * because pin_code and failed_login_attempts live on CUSTOMER per the ER diagram.
 *
 * The class diagram's BankDatabase.getAccount() and updateDatabase() are
 * realized here (CustomerDAO) and in AccountDAO — the DAO layer collectively
 * fulfils the BankDatabase responsibility from the class diagram.
 */
public class CustomerDAO {

    private final Connection conn;

    public CustomerDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    // ── Queries ──────────────────────────────────────────────────────────────

    /**
     * Looks up a customer by card number.
     * Returns null if the card is not found.
     */
    public Customer findByCardNumber(String cardNumber) throws SQLException {
        String sql = "SELECT customer_id, card_number, pin_code, failed_login_attempts " +
                     "FROM CUSTOMER WHERE card_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cardNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Looks up a customer by their primary key.
     */
    public Customer findById(int customerId) throws SQLException {
        String sql = "SELECT customer_id, card_number, pin_code, failed_login_attempts " +
                     "FROM CUSTOMER WHERE customer_id = ?";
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

    // ── Updates ──────────────────────────────────────────────────────────────

    /**
     * Increments failed_login_attempts by 1 for the given customer.
     * Called on each wrong PIN entry.
     */
    public void incrementFailedAttempts(int customerId) throws SQLException {
        String sql = "UPDATE CUSTOMER SET failed_login_attempts = failed_login_attempts + 1 " +
                     "WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        }
    }

    /**
     * Resets failed_login_attempts to 0 on a successful login.
     */
    public void resetFailedAttempts(int customerId) throws SQLException {
        String sql = "UPDATE CUSTOMER SET failed_login_attempts = 0 WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        }
    }

    // ── Mapping ──────────────────────────────────────────────────────────────

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("customer_id"),
                rs.getString("card_number"),
                rs.getString("pin_code"),
                rs.getInt("failed_login_attempts")
        );
    }
}
