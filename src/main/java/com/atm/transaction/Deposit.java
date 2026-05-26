package com.atm.transaction;

import com.atm.db.AccountDAO;
import com.atm.db.AtmDAO;
import com.atm.db.TransactionLogDAO;
import com.atm.model.Account;
import com.atm.model.AtmMachine;
import com.atm.model.TransactionLog;

import java.sql.SQLException;

/**
 * PATTERN: Command — Deposit (concrete command)
 * Reason: Encapsulates the deposit business logic as a self-contained command.
 *
 * From the class diagram:
 *   Deposit extends Transaction
 *     - amount : double
 *     + executeTransaction()
 *
 * Business rules (from requirements):
 *   1. Validate amount is positive.
 *   2. Credit the account balance.
 *   3. Increment ATM available_cash (physical cash entered the machine).
 *   4. Insert TRANSACTION_LOG row.
 */
public class Deposit extends Transaction {

    // ── Field from class diagram ─────────────────────────────────────────────
    private final double amount;

    // ── DAOs ─────────────────────────────────────────────────────────────────
    private final AccountDAO        accountDAO;
    private final AtmDAO            atmDAO;
    private final TransactionLogDAO logDAO;

    public Deposit(String accountNum, double amount,
                   AccountDAO accountDAO, AtmDAO atmDAO, TransactionLogDAO logDAO) {
        super(accountNum);
        this.amount     = amount;
        this.accountDAO = accountDAO;
        this.atmDAO     = atmDAO;
        this.logDAO     = logDAO;
    }

    @Override
    public TransactionResult executeTransaction() {
        try {
            // ── 1. Validate amount ───────────────────────────────────────────
            if (amount <= 0) {
                return TransactionResult.fail("Amount must be greater than zero.");
            }

            // ── 2. Load account ──────────────────────────────────────────────
            int accountId = Integer.parseInt(accountNum);
            Account account = accountDAO.findById(accountId);
            if (account == null) {
                return TransactionResult.fail("Account not found.");
            }

            // ── 3. Credit account ────────────────────────────────────────────
            account.credit(amount);
            accountDAO.updateBalance(account);

            // ── 4. Increment ATM cash (cash entered the machine) ─────────────
            AtmMachine atm = AtmMachine.getInstance();
            atm.receiveCash(amount);
            atmDAO.updateAvailableCash(atm);

            // ── 5. Log the transaction ───────────────────────────────────────
            TransactionLog log = new TransactionLog(accountId, null, "DEPOSIT", amount);
            logDAO.insertLog(log);

            return TransactionResult.ok(
                "Deposit successful. Your funds are now available.",
                amount,
                account.getBalance()
            );

        } catch (NumberFormatException e) {
            return TransactionResult.fail("Invalid account identifier.");
        } catch (SQLException e) {
            return TransactionResult.fail("Database error: " + e.getMessage());
        }
    }
}
