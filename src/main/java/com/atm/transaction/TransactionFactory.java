package com.atm.transaction;

import com.atm.db.AccountDAO;
import com.atm.db.AtmDAO;
import com.atm.db.TransactionLogDAO;

/**
 * PATTERN: Factory — TransactionFactory
 * Reason: The controller should not need to know which concrete Transaction
 * subclass to instantiate or which DAOs to wire. The factory encapsulates
 * object creation, keeps controllers thin, and makes adding new transaction
 * types a single-file change.
 *
 * Style matches the professor's PizzaFactory reference:
 *   - One createXxx() method per transaction type (explicit, type-safe API)
 *   - No reflection or over-engineering
 *
 * Supported types (matching transaction_type values in TRANSACTION_LOG):
 *   "WITHDRAWAL"      → Withdrawal
 *   "DEPOSIT"         → Deposit
 *   "TRANSFER"        → Transfer
 *   "BALANCE_INQUIRY" → BalanceInquiry
 */
public class TransactionFactory {

    // ── Shared DAO instances (DAOs are stateless — safe to share) ────────────
    private final AccountDAO        accountDAO;
    private final AtmDAO            atmDAO;
    private final TransactionLogDAO logDAO;

    public TransactionFactory() {
        this.accountDAO = new AccountDAO();
        this.atmDAO     = new AtmDAO();
        this.logDAO     = new TransactionLogDAO();
    }

    // ── Factory methods ──────────────────────────────────────────────────────

    /**
     * Creates a Withdrawal command for the given account and amount.
     */
    public Withdrawal createWithdrawal(String accountNum, double amount) {
        return new Withdrawal(accountNum, amount, accountDAO, atmDAO, logDAO);
    }

    /**
     * Creates a Deposit command for the given account and amount.
     */
    public Deposit createDeposit(String accountNum, double amount) {
        return new Deposit(accountNum, amount, accountDAO, atmDAO, logDAO);
    }

    /**
     * Creates a Transfer command: deducts from accountNum, records targetCreditCard.
     */
    public Transfer createTransfer(String accountNum, String targetCreditCard, double amount) {
        return new Transfer(accountNum, targetCreditCard, amount, accountDAO, logDAO);
    }

    /**
     * Creates a BalanceInquiry command for the given account.
     */
    public BalanceInquiry createBalanceInquiry(String accountNum) {
        return new BalanceInquiry(accountNum, accountDAO, logDAO);
    }

    /**
     * Generic factory method: creates the correct concrete Transaction from a
     * type string and parameters array. Useful when the type is determined at
     * runtime (e.g., replaying commands).
     *
     * @param type   one of "WITHDRAWAL", "DEPOSIT", "TRANSFER", "BALANCE_INQUIRY"
     * @param params [0] = accountNum, [1] = amount (as String), [2] = targetCreditCard (Transfer only)
     */
    public Transaction create(String type, String... params) {
        return switch (type.toUpperCase()) {
            case "WITHDRAWAL"      -> createWithdrawal(params[0], Double.parseDouble(params[1]));
            case "DEPOSIT"         -> createDeposit(params[0], Double.parseDouble(params[1]));
            case "TRANSFER"        -> createTransfer(params[0], params[2], Double.parseDouble(params[1]));
            case "BALANCE_INQUIRY" -> createBalanceInquiry(params[0]);
            default -> throw new IllegalArgumentException("Unknown transaction type: " + type);
        };
    }
}
