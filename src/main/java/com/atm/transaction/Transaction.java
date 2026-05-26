package com.atm.transaction;

/**
 * PATTERN: Command — Transaction (abstract command)
 * Reason: Every ATM operation (withdraw, deposit, transfer, balance inquiry)
 * is encapsulated as a self-contained command object. This decouples the
 * UI controllers (invoker) from the business logic (concrete commands) and
 * makes it trivial to add new transaction types without touching existing code.
 *
 * From the class diagram:
 *   Transaction (Abstract Class)
 *     - accountNum : String
 *     + executeTransaction() : abstract
 *
 * The return type is TransactionResult (not void) so controllers can react
 * to success/failure without coupling to exceptions for flow control.
 */
public abstract class Transaction {

    // ── Field from class diagram ─────────────────────────────────────────────
    protected final String accountNum;   // source account ID as String (class diagram attribute)

    protected Transaction(String accountNum) {
        this.accountNum = accountNum;
    }

    /**
     * Executes the banking transaction and returns a result.
     * Concrete subclasses perform all DB reads/writes here.
     *
     * @return TransactionResult indicating success or failure with details
     */
    public abstract TransactionResult executeTransaction();

    public String getAccountNum() { return accountNum; }
}
