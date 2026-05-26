package com.atm.transaction;

import com.atm.db.AccountDAO;
import com.atm.db.DatabaseConnection;
import com.atm.db.TransactionLogDAO;
import com.atm.model.Account;
import com.atm.model.TransactionLog;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * PATTERN: Command — Transfer (concrete command)
 * Reason: Encapsulates the full money-transfer logic as one self-contained
 * command, keeping the controller free of any business details.
 *
 * From the class diagram:
 *   Transfer extends Transaction
 *     - amount           : double
 *     - targetAccountNum : String
 *     + executeTransaction()
 *
 * Business rules (from requirements):
 *   1. Validate amount is positive.
 *   2. Verify source account has sufficient balance.
 *   3. Execute debit (source) as a single JDBC transaction.
 *   4. Insert one TRANSACTION_LOG row with source_account_id and
 *      target_account_reference (the external credit card number).
 */
public class Transfer extends Transaction {

    // ── Fields from class diagram (modified for CRITICAL INSTRUCTION 1) ──────
    private final double amount;
    private final String targetCreditCard;

    // ── DAOs ─────────────────────────────────────────────────────────────────
    private final AccountDAO        accountDAO;
    private final TransactionLogDAO logDAO;

    public Transfer(String accountNum, String targetCreditCard, double amount,
                    AccountDAO accountDAO, TransactionLogDAO logDAO) {
        super(accountNum);
        this.targetCreditCard = targetCreditCard;
        this.amount           = amount;
        this.accountDAO       = accountDAO;
        this.logDAO           = logDAO;
    }

    @Override
    public TransactionResult executeTransaction() {
        // ── 1. Validate amount ───────────────────────────────────────────────
        if (amount <= 0) {
            return TransactionResult.fail("Amount must be greater than zero.");
        }

        int sourceId;
        try {
            sourceId = Integer.parseInt(accountNum);
        } catch (NumberFormatException e) {
            return TransactionResult.fail("Invalid source account ID.");
        }

        // ── Use a JDBC transaction for atomicity ─────────────────────────────
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try {
            conn.setAutoCommit(false);  // begin JDBC transaction

            // ── 2. Load source account ───────────────────────────────────────
            Account source = accountDAO.findById(sourceId);
            if (source == null) {
                conn.rollback();
                conn.setAutoCommit(true);
                return TransactionResult.fail("Your account could not be found.");
            }

            // ── 3. Check source balance ──────────────────────────────────────
            if (source.getBalance() < amount) {
                conn.rollback();
                conn.setAutoCommit(true);
                return TransactionResult.fail(
                    "Insufficient balance. Current balance: $" +
                    String.format("%.2f", source.getBalance()));
            }

            // ── 4. Atomic debit ──────────────────────────────────────────────
            accountDAO.debitById(sourceId, amount);

            // ── 5. Log with external credit card reference ───────────────────
            TransactionLog log = new TransactionLog(sourceId, targetCreditCard, "TRANSFER", amount);
            logDAO.insertLog(log);

            conn.commit();            // all-or-nothing
            conn.setAutoCommit(true);

            double newBalance = source.getBalance() - amount;
            return TransactionResult.ok(
                "Transfer of $" + String.format("%.2f", amount) +
                " to credit card " + targetCreditCard + " was successful.",
                amount,
                newBalance
            );

        } catch (SQLException e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback failed: " + rollbackEx.getMessage());
            }
            return TransactionResult.fail("Database error during transfer: " + e.getMessage());
        }
    }
}
