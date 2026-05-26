package com.atm.controller;

import com.atm.SceneNavigator;
import com.atm.SessionContext;
import com.atm.transaction.Transaction;
import com.atm.transaction.TransactionResult;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Controller for amount_entry.fxml
 *
 * Shared by Withdrawal and Deposit flows; the mode ("WITHDRAWAL" or "DEPOSIT")
 * is read from SessionContext.getPendingMode() during initialize().
 *
 * Sequence diagram mapping (Withdraw Money):
 *   askForAmount()    → amount display shown, keypad active
 *   enterAmount()     → digit buttons build amount string
 *   checkAtmCash()    → inside Withdrawal.executeTransaction()
 *   checkAccountBalance() → inside Withdrawal.executeTransaction()
 *   balanceIsEnough() → result returned as TransactionResult
 *   giveCash / printReceipt → ResultController shows the outcome
 */
public class AmountEntryController {

    @FXML private Label  titleLabel;
    @FXML private Label  subtitleLabel;
    @FXML private Label  amountDisplay;
    @FXML private Button backspaceBtn;
    @FXML private Label  errorLabel;

    private final StringBuilder amountBuffer = new StringBuilder("0");
    private boolean hasDecimal = false;

    @FXML
    private void initialize() {
        // Apply backspace style
        backspaceBtn.getStyleClass().add("keypad-btn-clear");

        // Set title based on mode
        String mode = SessionContext.getPendingMode();
        if ("WITHDRAWAL".equals(mode)) {
            titleLabel.setText("Withdraw Cash");
            subtitleLabel.setText("Enter the amount you wish to withdraw.");
        } else {
            titleLabel.setText("Deposit Cash");
            subtitleLabel.setText("Enter the amount you wish to deposit.");
        }
        refreshDisplay();
    }

    // ── Keypad handlers ───────────────────────────────────────────────────────

    @FXML
    private void onDigit(ActionEvent event) {
        Button btn    = (Button) event.getSource();
        String digit  = btn.getText();

        // Limit to reasonable length (10 digits + decimal + 2 cents)
        if (amountBuffer.length() >= 13) return;

        // Prevent leading zeros (except "0.xx")
        if ("0".equals(amountBuffer.toString()) && !"0".equals(digit)) {
            amountBuffer.setLength(0);
        }

        // Limit to 2 decimal places
        int dotPos = amountBuffer.indexOf(".");
        if (dotPos >= 0 && amountBuffer.length() - dotPos > 2) return;

        amountBuffer.append(digit);
        refreshDisplay();
        clearError();
    }

    @FXML
    private void onDecimal() {
        if (hasDecimal) return;
        if (amountBuffer.length() == 0) amountBuffer.append("0");
        amountBuffer.append(".");
        hasDecimal = true;
        refreshDisplay();
        clearError();
    }

    @FXML
    private void onBackspace() {
        if (amountBuffer.length() == 0) return;
        char removed = amountBuffer.charAt(amountBuffer.length() - 1);
        if (removed == '.') hasDecimal = false;
        amountBuffer.deleteCharAt(amountBuffer.length() - 1);
        if (amountBuffer.length() == 0) amountBuffer.append("0");
        refreshDisplay();
        clearError();
    }

    // ── Action handlers ───────────────────────────────────────────────────────

    /** Confirm — validates amount, creates and executes the transaction command. */
    @FXML
    private void onConfirm() {
        double amount;
        try {
            amount = Double.parseDouble(amountBuffer.toString());
        } catch (NumberFormatException e) {
            showError("Invalid amount. Please enter a number.");
            return;
        }

        if (amount <= 0) {
            showError("Amount must be greater than $0.00.");
            return;
        }

        String accountNum = String.valueOf(SessionContext.getCurrentAccount().getAccountId());
        String mode       = SessionContext.getPendingMode();

        // ── Build and execute the correct Command via Factory + Invoker ───────
        Transaction cmd;
        if ("WITHDRAWAL".equals(mode)) {
            cmd = SessionContext.getFactory().createWithdrawal(accountNum, amount);
        } else {
            cmd = SessionContext.getFactory().createDeposit(accountNum, amount);
        }

        SessionContext.getInvoker().setCommand(cmd);
        TransactionResult result = SessionContext.getInvoker().executeCommand();

        // Navigate to result screen
        ResultController ctrl = SceneNavigator.loadAndNavigate("/fxml/result.fxml");
        ctrl.initData(result, mode);
    }

    /** Cancel — return to main menu without executing any transaction. */
    @FXML
    private void onCancel() {
        SceneNavigator.navigateTo("/fxml/main_menu.fxml");
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private void refreshDisplay() {
        amountDisplay.setText("$" + amountBuffer.toString());
    }

    private void showError(String msg) { errorLabel.setText(msg); }
    private void clearError()          { errorLabel.setText(""); }
}
