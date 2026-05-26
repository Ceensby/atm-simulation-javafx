package com.atm;

import com.atm.model.Account;
import com.atm.model.Customer;
import com.atm.transaction.TransactionFactory;
import com.atm.transaction.TransactionInvoker;

/**
 * Holds all state that must survive screen-to-screen navigation within one
 * login session. Using a static context avoids coupling controllers to each
 * other; every controller reads/writes through this single place.
 *
 * startSession() is called on a successful login.
 * endSession()   is called on End Session or account lock-out.
 */
public class SessionContext {

    // ── Session data ─────────────────────────────────────────────────────────
    private static Customer          currentCustomer;
    private static Account           currentAccount;

    // ── Shared Command-pattern objects (one factory + one invoker per session) ─
    private static final TransactionFactory  factory  = new TransactionFactory();
    private static final TransactionInvoker  invoker  = new TransactionInvoker();

    // ── Pending transaction type (used to pass mode to AmountEntryController) ─
    private static String pendingMode; // "WITHDRAWAL" | "DEPOSIT"

    private SessionContext() {}

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    public static void startSession(Customer customer, Account account) {
        currentCustomer = customer;
        currentAccount  = account;
        invoker.clearHistory();
        pendingMode = null;
    }

    public static void endSession() {
        currentCustomer = null;
        currentAccount  = null;
        invoker.clearHistory();
        pendingMode = null;
    }

    public static boolean hasActiveSession() {
        return currentCustomer != null && currentAccount != null;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public static Customer         getCurrentCustomer()            { return currentCustomer; }
    public static Account          getCurrentAccount()             { return currentAccount; }
    public static TransactionFactory getFactory()                  { return factory; }
    public static TransactionInvoker getInvoker()                  { return invoker; }
    public static String           getPendingMode()                { return pendingMode; }
    public static void             setPendingMode(String mode)     { pendingMode = mode; }

    /** Refreshes the cached account balance after a transaction mutates it. */
    public static void setCurrentAccount(Account account) {
        currentAccount = account;
    }
}
