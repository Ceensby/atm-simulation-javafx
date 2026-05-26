package com.atm.model;

/**
 * Domain model: represents the physical ATM machine (ATM_MACHINE table).
 *
 * From the class diagram:
 *   - currentCash: double — tracks physical money in the machine
 *   - startSimulation() and authenticateUser() are orchestration methods
 *     handled at the controller/service layer; this model class is a pure
 *     data carrier for the ATM_MACHINE row.
 *
 * PATTERN: Singleton — AtmMachine
 * Reason: There is only one physical ATM unit in this simulation. A singleton
 * guarantees that all parts of the application reference the same hardware
 * state (available_cash) without creating inconsistent copies.
 * (DatabaseConnection is the other Singleton — see DatabaseConnection.java.)
 */
public class AtmMachine {

    // ── Singleton ────────────────────────────────────────────────────────────
    private static AtmMachine instance;

    /** Returns the single AtmMachine instance, populated from the DB by AtmDAO. */
    public static synchronized AtmMachine getInstance() {
        if (instance == null) {
            instance = new AtmMachine();
        }
        return instance;
    }

    // ── Fields (ATM_MACHINE table) ───────────────────────────────────────────
    private int    atmId;
    private double availableCash;   // currentCash from the class diagram

    private AtmMachine() {}

    // ── Business helpers ─────────────────────────────────────────────────────

    /**
     * Returns true if the ATM physically has enough cash to satisfy the request.
     * Called during withdrawal validation before debiting the account.
     */
    public boolean hasSufficientCash(double amount) {
        return availableCash >= amount;
    }

    /**
     * Reduces the physical cash in the machine after a successful withdrawal.
     * The AtmDAO is responsible for persisting this to ATM_MACHINE.available_cash.
     */
    public void dispenseCash(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Dispense amount must be positive");
        if (!hasSufficientCash(amount)) throw new IllegalStateException("ATM has insufficient cash");
        this.availableCash -= amount;
    }

    /**
     * Increases the physical cash after a deposit.
     * The AtmDAO is responsible for persisting this to ATM_MACHINE.available_cash.
     */
    public void receiveCash(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Receive amount must be positive");
        this.availableCash += amount;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int getAtmId() { return atmId; }
    public void setAtmId(int atmId) { this.atmId = atmId; }

    public double getAvailableCash() { return availableCash; }
    public void setAvailableCash(double availableCash) { this.availableCash = availableCash; }

    @Override
    public String toString() {
        return "AtmMachine{id=" + atmId + ", availableCash=" + availableCash + "}";
    }
}
