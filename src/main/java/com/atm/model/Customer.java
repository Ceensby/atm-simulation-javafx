package com.atm.model;

/**
 * Domain model: represents a bank customer (CUSTOMER table).
 *
 * Persistence note — ER vs Class Diagram reconciliation:
 *   The class diagram places pin and failedAttempts on Account, but the ER
 *   diagram places pin_code and failed_login_attempts on CUSTOMER. Per the
 *   agreed resolution: persistence follows the ER diagram. Therefore pin and
 *   failedAttempts live here on Customer, and the DAO maps them from the
 *   CUSTOMER row. Balance operations belong to Account.
 */
public class Customer {

    private int    customerId;
    private String cardNumber;
    private String pinCode;
    private int    failedLoginAttempts;

    public Customer() {}

    public Customer(int customerId, String cardNumber, String pinCode, int failedLoginAttempts) {
        this.customerId          = customerId;
        this.cardNumber          = cardNumber;
        this.pinCode             = pinCode;
        this.failedLoginAttempts = failedLoginAttempts;
    }

    // ── Authentication helpers ───────────────────────────────────────────────

    /** Maximum failed PIN attempts before the customer is locked out. */
    public static final int MAX_FAILED_ATTEMPTS = 3;

    /**
     * Returns true if this customer's account is locked due to too many
     * failed PIN attempts (failed_login_attempts >= 3).
     */
    public boolean isLocked() {
        return failedLoginAttempts >= MAX_FAILED_ATTEMPTS;
    }

    /**
     * Checks the supplied PIN against the stored pin_code.
     * Case-sensitive exact match (PINs are numeric strings).
     */
    public boolean validatePin(String inputPin) {
        return pinCode != null && pinCode.equals(inputPin);
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getPinCode() { return pinCode; }
    public void setPinCode(String pinCode) { this.pinCode = pinCode; }

    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    @Override
    public String toString() {
        return "Customer{id=" + customerId + ", card=****" +
               cardNumber.substring(Math.max(0, cardNumber.length() - 4)) + "}";
    }
}
