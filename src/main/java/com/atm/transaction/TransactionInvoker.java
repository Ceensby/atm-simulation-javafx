package com.atm.transaction;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * PATTERN: Command — TransactionInvoker (the Invoker)
 * Reason: The invoker is responsible for triggering command execution and
 * optionally maintaining a history of executed commands. This mirrors the
 * professor's RemoteControl example (setCommand / pressButton) but extended
 * to track history — useful for displaying a session receipt or audit trail.
 *
 * Usage (mirrors professor's RemoteControl style):
 *   invoker.setCommand(factory.createWithdrawal(...));
 *   TransactionResult result = invoker.executeCommand();
 */
public class TransactionInvoker {

    // ── Current command to execute ───────────────────────────────────────────
    private Transaction command;

    // ── History of all executed transactions this session ────────────────────
    private final Deque<Transaction> history = new ArrayDeque<>();

    /** Sets the command to be executed on the next call to executeCommand(). */
    public void setCommand(Transaction command) {
        this.command = command;
    }

    /**
     * Executes the currently set command, stores it in history, and returns
     * the result. Throws IllegalStateException if no command has been set.
     */
    public TransactionResult executeCommand() {
        if (command == null) {
            throw new IllegalStateException("No command set. Call setCommand() first.");
        }
        TransactionResult result = command.executeTransaction();
        history.push(command);    // prepend — most-recent first
        command = null;           // clear so accidental double-execution is impossible
        return result;
    }

    /**
     * Returns an unmodifiable view of the executed-command history for this
     * session (most recent first). Useful for the receipt screen.
     */
    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history.stream().toList());
    }

    /** Clears the session history (called on End Session / new login). */
    public void clearHistory() {
        history.clear();
    }
}
