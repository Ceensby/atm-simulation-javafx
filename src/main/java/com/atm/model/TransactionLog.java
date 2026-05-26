package com.atm.model;

import java.time.LocalDateTime;

/**
 * Domain model: one row in TRANSACTION_LOG.
 * Immutable after construction — logs are append-only records.
 *
 * For a "Transfer", both sourceAccountId and targetAccountId are set.
 * For Withdrawal / Deposit / BalanceInquiry, targetAccountId is 0 (unset).
 */
public class TransactionLog {

    private int           transactionId;
    private int           sourceAccountId;
    private String        targetAccountReference;   // null means not applicable
    private String        transactionType;   // "WITHDRAWAL" | "DEPOSIT" | "TRANSFER" | "BALANCE_INQUIRY"
    private double        amount;
    private LocalDateTime createdAt;

    public TransactionLog() {}

    public TransactionLog(int sourceAccountId,
                          String targetAccountReference,
                          String transactionType,
                          double amount) {
        this.sourceAccountId        = sourceAccountId;
        this.targetAccountReference = targetAccountReference;
        this.transactionType = transactionType;
        this.amount          = amount;
        this.createdAt       = LocalDateTime.now();
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public int getSourceAccountId() { return sourceAccountId; }
    public void setSourceAccountId(int sourceAccountId) { this.sourceAccountId = sourceAccountId; }

    public String getTargetAccountReference() { return targetAccountReference; }
    public void setTargetAccountReference(String targetAccountReference) { this.targetAccountReference = targetAccountReference; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "TransactionLog{id=" + transactionId +
               ", type=" + transactionType +
               ", amount=" + amount +
               ", src=" + sourceAccountId +
               ", tgtRef=" + (targetAccountReference == null ? "N/A" : targetAccountReference) + "}";
    }
}
