package com.atm.controller;

import com.atm.SceneNavigator;
import com.atm.SessionContext;
import com.atm.db.AccountDAO;
import com.atm.model.Account;
import com.atm.transaction.TransactionResult;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

/**
 * Controller for result.fxml
 *
 * Populated by calling initData(result, transactionType) immediately after
 * loading via SceneNavigator.loadAndNavigate().
 *
 * Sequence diagram mapping (Withdraw Money, steps 7–9):
 *   giveCashToCustomer() / printReceipt() / returnCard()
 *   → this screen acts as the "receipt" step, showing all details.
 */
public class ResultController {

    @FXML private VBox  resultCard;
    @FXML private Label resultIcon;
    @FXML private Label resultTitle;
    @FXML private Label resultMessage;
    @FXML private VBox  receiptCard;
    @FXML private Label typeValue;
    @FXML private HBox  amountRow;
    @FXML private Label amountValue;
    @FXML private Label balanceValue;
    @FXML private Label accountValue;

    // ── Called by the navigating controller after loadAndNavigate() ──────────

    /**
     * Populates the screen with the transaction result.
     *
     * @param result          the outcome from executeTransaction()
     * @param transactionType "WITHDRAWAL" | "DEPOSIT" | "TRANSFER" | "BALANCE_INQUIRY"
     */
    public void initData(TransactionResult result, String transactionType) {
        if (result.isSuccess()) {
            styleSuccess();
        } else {
            styleFailure();
        }

        resultMessage.setText(result.getMessage());

        // ── Receipt details ───────────────────────────────────────────────────
        typeValue.setText(friendlyType(transactionType));

        // Amount row: hide for balance inquiry
        if ("BALANCE_INQUIRY".equals(transactionType)) {
            amountRow.setVisible(false);
            amountRow.setManaged(false);
        } else {
            amountValue.setText("$" + String.format("%,.2f", result.getAmount()));
        }

        // Balance
        if (result.isSuccess()) {
            balanceValue.setText("$" + String.format("%,.2f", result.getNewBalance()));
            // Update cached account balance in session
            try {
                Account fresh = new AccountDAO().findById(
                        SessionContext.getCurrentAccount().getAccountId());
                if (fresh != null) SessionContext.setCurrentAccount(fresh);
            } catch (SQLException ignored) { /* non-critical */ }
        } else {
            balanceValue.setText("—");
        }

        // Account
        accountValue.setText("#" + SessionContext.getCurrentAccount().getAccountNumber());
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    @FXML
    private void onBackToMenu() {
        SceneNavigator.navigateTo("/fxml/main_menu.fxml");
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private void styleSuccess() {
        resultCard.getStyleClass().setAll("result-card-success");
        resultIcon.setText("\u2713");            // ✓
        resultIcon.getStyleClass().setAll("result-icon-success");
        resultTitle.setText("Transaction Successful");
        resultTitle.getStyleClass().setAll("result-title-success");
    }

    private void styleFailure() {
        resultCard.getStyleClass().setAll("result-card-failure");
        resultIcon.setText("\u2717");            // ✗
        resultIcon.getStyleClass().setAll("result-icon-failure");
        resultTitle.setText("Transaction Failed");
        resultTitle.getStyleClass().setAll("result-title-failure");
    }

    private String friendlyType(String type) {
        return switch (type) {
            case "WITHDRAWAL"      -> "Cash Withdrawal";
            case "DEPOSIT"         -> "Cash Deposit";
            case "TRANSFER"        -> "Fund Transfer";
            case "BALANCE_INQUIRY" -> "Balance Inquiry";
            default                -> type;
        };
    }
}
