package com.atm.model;

/**
 * Domain model: represents a bank account (ACCOUNT table).
 *
 * Per the ER-vs-class-diagram reconciliation:
 *   - balance lives here (ACCOUNT.balance in the ER diagram).
 *   - credit() and debit() are the balance-mutation methods from the class diagram.
 *   - pin and failedAttempts are NOT on Account — they belong to Customer (see Customer.java).
 *   - accountNumber is stored as the account_id (integer PK) cast to String to match the
 *     class diagram attribute name while staying consistent with the ER schema.
 */
public class Account {

    private int    accountId;    // account_id (PK) — also serves as the "accountNumber"
    private int    customerId;   // FK → CUSTOMER
    private double balance;

    public Account() {}

    public Account(int accountId, int customerId, double balance) {
        this.accountId  = accountId;
        this.customerId = customerId;
        this.balance    = balance;
    }

    // ── Balance operations (from class diagram) ──────────────────────────────

    /**
     * Credits (adds) the given amount to this account's balance.
     * The DAO is responsible for persisting this change to the DB.
     *
     * @param amount must be positive
     */
    public void credit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Credit amount must be positive");
        this.balance += amount;
    }

    /**
     * Debits (subtracts) the given amount from this account's balance.
     * The DAO is responsible for persisting this change to the DB.
     *
     * @param amount must be positive and <= current balance
     */
    public void debit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Debit amount must be positive");
        if (amount > this.balance) throw new IllegalStateException("Insufficient account balance");
        this.balance -= amount;
    }

    /**
     * Convenience method: returns the account_id as a String so callers
     * can treat it like "accountNumber" from the class diagram.
     */
    public String getAccountNumber() {
        return String.valueOf(accountId);
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    @Override
    public String toString() {
        return "Account{id=" + accountId + ", balance=" + balance + "}";
    }
}
