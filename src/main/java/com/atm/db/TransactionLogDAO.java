package com.atm.db;

import com.atm.model.TransactionLog;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Data Access Object for the TRANSACTION_LOG table.
 *
 * All inserts go through this DAO. For Transfer transactions, both
 * source_account_id and target_account_reference are written.
 * For all other types, target_account_reference is NULL in the DB.
 */
public class TransactionLogDAO {

    private final Connection conn;

    public TransactionLogDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    // ── Insert ───────────────────────────────────────────────────────────────

    /**
     * Appends a transaction record to TRANSACTION_LOG.
     * Pass targetAccountReference = null for non-transfer transactions.
     *
     * @return the auto-generated transaction_id
     */
    public int insertLog(TransactionLog log) throws SQLException {
        String sql = """
                INSERT INTO TRANSACTION_LOG
                    (source_account_id, target_account_reference, transaction_type, amount, created_at)
                VALUES (?, ?, ?, ?, datetime('now'))
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, log.getSourceAccountId());

            if (log.getTargetAccountReference() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, log.getTargetAccountReference());
            }

            ps.setString(3, log.getTransactionType());
            ps.setDouble(4, log.getAmount());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    log.setTransactionId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    // ── Query ────────────────────────────────────────────────────────────────

    /**
     * Returns the last N transaction logs for a given account (source or target).
     * Used to populate the receipt / history screen.
     */
    public java.util.List<TransactionLog> findRecentByAccountId(int accountId, int limit)
            throws SQLException {
        String sql = """
                SELECT transaction_id, source_account_id, target_account_reference,
                       transaction_type, amount, created_at
                FROM TRANSACTION_LOG
                WHERE source_account_id = ?
                ORDER BY transaction_id DESC
                LIMIT ?
                """;
        java.util.List<TransactionLog> list = new java.util.ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // ── Mapping ──────────────────────────────────────────────────────────────

    private TransactionLog mapRow(ResultSet rs) throws SQLException {
        TransactionLog log = new TransactionLog();
        log.setTransactionId(rs.getInt("transaction_id"));
        log.setSourceAccountId(rs.getInt("source_account_id"));
        log.setTargetAccountReference(rs.getString("target_account_reference"));
        log.setTransactionType(rs.getString("transaction_type"));
        log.setAmount(rs.getDouble("amount"));
        String ts = rs.getString("created_at");
        if (ts != null) {
            log.setCreatedAt(LocalDateTime.parse(ts.replace(" ", "T")));
        }
        return log;
    }
}
