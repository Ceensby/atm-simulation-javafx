package com.atm.db;

import com.atm.model.AtmMachine;

import java.sql.*;

/**
 * Data Access Object for the ATM_MACHINE table.
 *
 * Loads the single ATM row from the DB into the AtmMachine singleton and
 * persists any cash-level changes back after each transaction.
 */
public class AtmDAO {

    private final Connection conn;

    public AtmDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    // ── Load ─────────────────────────────────────────────────────────────────

    /**
     * Loads the first ATM_MACHINE row and populates the AtmMachine singleton.
     * Call once during application startup (in App.start()).
     */
    public AtmMachine loadAtmMachine() throws SQLException {
        String sql = "SELECT atm_id, available_cash FROM ATM_MACHINE LIMIT 1";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                AtmMachine atm = AtmMachine.getInstance();
                atm.setAtmId(rs.getInt("atm_id"));
                atm.setAvailableCash(rs.getDouble("available_cash"));
                return atm;
            }
        }
        throw new SQLException("No ATM_MACHINE row found — seed data may be missing.");
    }

    // ── Persist ──────────────────────────────────────────────────────────────

    /**
     * Persists the current in-memory available_cash of the ATM to the DB.
     * Called after every withdrawal (cash decreases) and deposit (cash increases).
     */
    public void updateAvailableCash(AtmMachine atm) throws SQLException {
        String sql = "UPDATE ATM_MACHINE SET available_cash = ? WHERE atm_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, atm.getAvailableCash());
            ps.setInt(2, atm.getAtmId());
            ps.executeUpdate();
        }
    }
}
