package com.atm.transaction;

import com.atm.db.AccountDAO;
import com.atm.db.AtmDAO;
import com.atm.db.TransactionLogDAO;
import com.atm.model.Account;
import com.atm.model.AtmMachine;
import com.atm.model.TransactionLog;

import java.sql.SQLException;

/**
 * PATTERN: Command — Withdrawal (concrete command)
 * Reason: Encapsulates the full withdrawal business logic as one self-contained
 * object that the invoker can execute without knowing the details.
 *
 * From the class diagram:
 *   Withdrawal extends Transaction
 *     - amount : double
 *     + executeTransaction()
 *
 * Business rules (from requirements):
 *   1. Validate amount is positive.
 *   2. Check ATM_MACHINE.available_cash >= amount  (physical cash check).
 *   3. Check ACCOUNT.balance >= amount             (account balance check).
 *   4. Debit the account.
 *   5. Decrement ATM available_cash.
 *   6. Insert TRANSACTION_LOG row.
 */
public class Withdrawal extends Transaction {

    // ── Field from class diagram ─────────────────────────────────────────────
    private final double amount;

    // ── DAOs injected at construction time ───────────────────────────────────
    private final AccountDAO        accountDAO;
    private final AtmDAO            atmDAO;
    private final TransactionLogDAO logDAO;

    public Withdrawal(String accountNum, double amount,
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

            // ── 3. Check ATM physical cash ───────────────────────────────────
            AtmMachine atm = AtmMachine.getInstance();
            if (!atm.hasSufficientCash(amount)) {
                return TransactionResult.fail(
                    "The ATM does not have enough cash. " +
                    "Available: $" + String.format("%.2f", atm.getAvailableCash()));
            }

            // ── 4. Check account balance ─────────────────────────────────────
            if (account.getBalance() < amount) {
                return TransactionResult.fail(
                    "Insufficient account balance. " +
                    "Current balance: $" + String.format("%.2f", account.getBalance()));
            }

            // ── 5. Debit account ─────────────────────────────────────────────
            account.debit(amount);
            accountDAO.updateBalance(account);

            // ── 6. Decrement ATM cash ────────────────────────────────────────
            atm.dispenseCash(amount);
            atmDAO.updateAvailableCash(atm);

            // ── 7. Log the transaction ───────────────────────────────────────
            TransactionLog log = new TransactionLog(accountId, null, "WITHDRAWAL", amount);
            logDAO.insertLog(log);

            return TransactionResult.ok(
                "Withdrawal successful. Please take your cash.",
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
