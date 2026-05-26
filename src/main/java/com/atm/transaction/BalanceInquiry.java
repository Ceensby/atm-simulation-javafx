package com.atm.transaction;

import com.atm.db.AccountDAO;
import com.atm.db.TransactionLogDAO;
import com.atm.model.Account;
import com.atm.model.TransactionLog;

import java.sql.SQLException;

/**
 * PATTERN: Command — BalanceInquiry (concrete command)
 * Reason: Even a read-only operation is modelled as a command so the invoker
 * treats all ATM actions uniformly — no special-casing in controllers.
 *
 * From the class diagram: BalanceInquiry is implied by the "Balance Check"
 * use case and the Transaction hierarchy. No extra fields beyond accountNum.
 *
 * Business rules (from requirements):
 *   1. Fetch current balance from the DB (read-only — no money moves).
 *   2. Optionally log the inquiry (logged with amount = 0).
 */
public class BalanceInquiry extends Transaction {

    // ── DAOs ─────────────────────────────────────────────────────────────────
    private final AccountDAO        accountDAO;
    private final TransactionLogDAO logDAO;

    public BalanceInquiry(String accountNum,
                          AccountDAO accountDAO, TransactionLogDAO logDAO) {
        super(accountNum);
        this.accountDAO = accountDAO;
        this.logDAO     = logDAO;
    }

    @Override
    public TransactionResult executeTransaction() {
        try {
            int accountId = Integer.parseInt(accountNum);
            Account account = accountDAO.findById(accountId);
            if (account == null) {
                return TransactionResult.fail("Account not found.");
            }

            // Log the inquiry (amount = 0 signals read-only)
            TransactionLog log = new TransactionLog(accountId, null, "BALANCE_INQUIRY", 0.0);
            logDAO.insertLog(log);

            return TransactionResult.ok(
                "Your current balance is shown below.",
                0,
                account.getBalance()
            );

        } catch (NumberFormatException e) {
            return TransactionResult.fail("Invalid account identifier.");
        } catch (SQLException e) {
            return TransactionResult.fail("Database error: " + e.getMessage());
        }
    }
}
