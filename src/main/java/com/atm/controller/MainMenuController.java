package com.atm.controller;

import com.atm.SceneNavigator;
import com.atm.SessionContext;
import com.atm.model.Account;
import com.atm.transaction.Transaction;
import com.atm.transaction.TransactionResult;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller for main_menu.fxml
 *
 * Each button delegates to the appropriate screen or, for Check Balance,
 * executes immediately via the Command pattern and navigates to the result.
 *
 * Sequence diagram mapping:
 *   showMainMenu()      → initialize() populates account info
 *   clickBalanceButton()→ onCheckBalance() creates + executes BalanceInquiry command
 *   other buttons       → navigate to dedicated input screens
 */
public class MainMenuController {

    @FXML private Label welcomeLabel;
    @FXML private Label accountLabel;

    @FXML
    private void initialize() {
        Account account = SessionContext.getCurrentAccount();
        if (account != null) {
            welcomeLabel.setText("Welcome Back!");
            accountLabel.setText("Account #" + account.getAccountNumber()
                    + "   \u2014   Balance: $"
                    + String.format("%,.2f", account.getBalance()));
        }
    }

    // ── Menu action handlers ──────────────────────────────────────────────────

    /**
     * Check Balance — executes immediately (no amount needed).
     * Uses Command pattern: factory creates the command, invoker runs it.
     */
    @FXML
    private void onCheckBalance() {
        String accountNum = String.valueOf(SessionContext.getCurrentAccount().getAccountId());

        Transaction cmd = SessionContext.getFactory().createBalanceInquiry(accountNum);
        SessionContext.getInvoker().setCommand(cmd);
        TransactionResult result = SessionContext.getInvoker().executeCommand();

        ResultController ctrl = SceneNavigator.loadAndNavigate("/fxml/result.fxml");
        ctrl.initData(result, "BALANCE_INQUIRY");
    }

    /** Withdraw — navigate to amount-entry screen in WITHDRAWAL mode. */
    @FXML
    private void onWithdraw() {
        SessionContext.setPendingMode("WITHDRAWAL");
        SceneNavigator.navigateTo("/fxml/amount_entry.fxml");
    }

    /** Deposit — navigate to amount-entry screen in DEPOSIT mode. */
    @FXML
    private void onDeposit() {
        SessionContext.setPendingMode("DEPOSIT");
        SceneNavigator.navigateTo("/fxml/amount_entry.fxml");
    }

    /** Transfer — navigate to the dedicated transfer screen. */
    @FXML
    private void onTransfer() {
        SceneNavigator.navigateTo("/fxml/transfer.fxml");
    }

    /**
     * End Session — clears session state and returns to the login screen.
     * Matches the sequence diagram: "system returns the card, clears the screen,
     * and safely closes the user's account connection."
     */
    @FXML
    private void onEndSession() {
        SessionContext.endSession();
        SceneNavigator.navigateTo("/fxml/login.fxml");
    }
}
