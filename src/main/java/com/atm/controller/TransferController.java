package com.atm.controller;

import com.atm.SceneNavigator;
import com.atm.SessionContext;
import com.atm.transaction.Transaction;
import com.atm.transaction.TransactionResult;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Controller for transfer.fxml
 *
 * Collects: target account number + amount.
 * Creates a Transfer command via TransactionFactory, executes it through
 * TransactionInvoker (which handles the atomic JDBC transaction internally),
 * then navigates to the result screen.
 */
public class TransferController {

    @FXML private TextField targetAccountField;
    @FXML private Label     amountDisplay;
    @FXML private Button    backspaceBtn;
    @FXML private Label     errorLabel;

    private final StringBuilder amountBuffer = new StringBuilder("0");
    private boolean hasDecimal = false;

    @FXML
    private void initialize() {
        backspaceBtn.getStyleClass().add("keypad-btn-clear");

        // Target credit card field can be alphanumeric or have spaces/dashes.
        // No strict digit-only filter needed per requirements.

        refreshDisplay();
    }

    // ── Keypad handlers ───────────────────────────────────────────────────────

    @FXML
    private void onDigit(ActionEvent event) {
        Button btn   = (Button) event.getSource();
        String digit = btn.getText();

        if (amountBuffer.length() >= 13) return;
        if ("0".equals(amountBuffer.toString()) && !"0".equals(digit)) {
            amountBuffer.setLength(0);
        }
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

    @FXML
    private void onConfirm() {
        String targetAccount = targetAccountField.getText().trim();

        // ── Validate inputs ───────────────────────────────────────────────────
        if (targetAccount.isEmpty()) {
            showError("Please enter the target credit card number.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountBuffer.toString());
        } catch (NumberFormatException e) {
            showError("Invalid amount entered.");
            return;
        }

        if (amount <= 0) {
            showError("Amount must be greater than $0.00.");
            return;
        }

        String sourceAccountNum = String.valueOf(
                SessionContext.getCurrentAccount().getAccountId());

        // ── Create Transfer command via Factory, execute via Invoker ──────────
        Transaction cmd = SessionContext.getFactory()
                .createTransfer(sourceAccountNum, targetAccount, amount);

        SessionContext.getInvoker().setCommand(cmd);
        TransactionResult result = SessionContext.getInvoker().executeCommand();

        ResultController ctrl = SceneNavigator.loadAndNavigate("/fxml/result.fxml");
        ctrl.initData(result, "TRANSFER");
    }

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
