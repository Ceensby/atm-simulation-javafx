package com.atm.transaction;

/**
 * Holds the result of any executeTransaction() call.
 * Controllers read this to decide what to show on the Result screen.
 */
public class TransactionResult {

    private final boolean success;
    private final String  message;
    private final double  newBalance;    // updated balance after the transaction (0 if N/A)
    private final double  amount;

    public TransactionResult(boolean success, String message, double amount, double newBalance) {
        this.success    = success;
        this.message    = message;
        this.amount     = amount;
        this.newBalance = newBalance;
    }

    /** Convenience factory for a successful result. */
    public static TransactionResult ok(String message, double amount, double newBalance) {
        return new TransactionResult(true, message, amount, newBalance);
    }

    /** Convenience factory for a failed result. */
    public static TransactionResult fail(String message) {
        return new TransactionResult(false, message, 0, 0);
    }

    public boolean isSuccess()    { return success; }
    public String  getMessage()   { return message; }
    public double  getNewBalance(){ return newBalance; }
    public double  getAmount()    { return amount; }

    @Override
    public String toString() {
        return "TransactionResult{success=" + success + ", msg=" + message + "}";
    }
}
