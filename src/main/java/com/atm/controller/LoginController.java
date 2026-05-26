package com.atm.controller;

import com.atm.SceneNavigator;
import com.atm.SessionContext;
import com.atm.db.AccountDAO;
import com.atm.db.CustomerDAO;
import com.atm.model.Account;
import com.atm.model.Customer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;

/**
 * Controller for login.fxml
 *
 * Responsibilities (from sequence diagram — Login flow):
 *   insertCard()  → user enters card number in the TextField
 *   askForPin()   → PIN keypad is always visible
 *   enterPin(pin) → digit buttons build up the PIN buffer
 *   checkPin(pin) → ENTER button triggers authentication against CUSTOMER record
 *
 * Authentication rules:
 *   - Max 3 failed attempts (Customer.MAX_FAILED_ATTEMPTS)
 *   - On failure: increment failed_login_attempts, show remaining attempts
 *   - On 3rd failure: lock message shown, further login refused
 *   - On success: reset failed_login_attempts to 0, navigate to main menu
 */
public class LoginController {

    // ── FXML injected fields ──────────────────────────────────────────────────
    @FXML private TextField cardNumberField;
    @FXML private Label     pinDisplay;
    @FXML private GridPane  keypad;
    @FXML private Button    clearBtn;
    @FXML private Button    enterBtn;
    @FXML private Label     attemptsLabel;
    @FXML private Label     errorLabel;

    // ── State ─────────────────────────────────────────────────────────────────
    private final StringBuilder pinBuffer = new StringBuilder();
    private static final int MAX_PIN_LENGTH = 4;

    // ── DAOs ──────────────────────────────────────────────────────────────────
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO  accountDAO  = new AccountDAO();

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @FXML
    private void initialize() {
        // Apply special style classes to CLR and ENTER buttons
        clearBtn.getStyleClass().add("keypad-btn-clear");
        enterBtn.getStyleClass().add("keypad-btn-enter");

        // Restrict card-number field to digits only, max 16 chars
        cardNumberField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d{0,16}")) {
                cardNumberField.setText(oldVal);
            }
        });

        updatePinDisplay();
    }

    // ── Keypad handlers ───────────────────────────────────────────────────────

    /** Handles all digit button presses (0–9). */
    @FXML
    private void onDigit(ActionEvent event) {
        if (pinBuffer.length() >= MAX_PIN_LENGTH) return;
        Button btn = (Button) event.getSource();
        pinBuffer.append(btn.getText());
        updatePinDisplay();
        clearError();
    }

    /** CLR button: wipes the PIN buffer. */
    @FXML
    private void onClear() {
        pinBuffer.setLength(0);
        updatePinDisplay();
        clearError();
    }

    /** ENTER button: attempts authentication. */
    @FXML
    private void onEnter() {
        String cardNumber = cardNumberField.getText().trim();
        String pin        = pinBuffer.toString();

        // ── Basic client-side validation ─────────────────────────────────────
        if (cardNumber.isEmpty()) {
            showError("Please enter your card number.");
            return;
        }
        if (pin.isEmpty()) {
            showError("Please enter your PIN.");
            return;
        }
        if (pin.length() < MAX_PIN_LENGTH) {
            showError("PIN must be " + MAX_PIN_LENGTH + " digits.");
            return;
        }

        // ── Database authentication ───────────────────────────────────────────
        try {
            Customer customer = customerDAO.findByCardNumber(cardNumber);

            if (customer == null) {
                showError("Card number not recognised. Please try again.");
                pinBuffer.setLength(0);
                updatePinDisplay();
                return;
            }

            // Check if already locked
            if (customer.isLocked()) {
                showError("This card is blocked after too many failed attempts.\nPlease contact your bank.");
                disableKeypad();
                return;
            }

            // Validate PIN
            if (!customer.validatePin(pin)) {
                customerDAO.incrementFailedAttempts(customer.getCustomerId());
                // Reload to get updated count
                customer = customerDAO.findById(customer.getCustomerId());
                pinBuffer.setLength(0);
                updatePinDisplay();

                int remaining = Customer.MAX_FAILED_ATTEMPTS - customer.getFailedLoginAttempts();
                if (remaining <= 0) {
                    startLockoutTimer(customer.getCustomerId());
                } else {
                    attemptsLabel.setText("Incorrect PIN. " + remaining + " attempt(s) remaining.");
                    showError("");
                }
                return;
            }

            // ── Success ──────────────────────────────────────────────────────
            customerDAO.resetFailedAttempts(customer.getCustomerId());

            Account account = accountDAO.findByCustomerId(customer.getCustomerId());
            if (account == null) {
                showError("No account found for this card. Please contact your bank.");
                return;
            }

            SessionContext.startSession(customer, account);
            SceneNavigator.navigateTo("/fxml/main_menu.fxml");

        } catch (SQLException e) {
            showError("System error: " + e.getMessage());
        }
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private void updatePinDisplay() {
        int len = pinBuffer.length();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < MAX_PIN_LENGTH; i++) {
            sb.append(i < len ? "\u25CF" : "-"); // ● or -
            if (i < MAX_PIN_LENGTH - 1) sb.append("  ");
        }
        pinDisplay.setText(sb.toString());
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }

    private void clearError() {
        errorLabel.setText("");
    }

    private void disableKeypad() {
        cardNumberField.setDisable(true);
        keypad.setDisable(true);   // cascades to all child buttons
    }

    private void enableKeypad() {
        cardNumberField.setDisable(false);
        keypad.setDisable(false);
    }

    private void startLockoutTimer(int customerId) {
        disableKeypad();
        final int[] secondsRemaining = {20};

        javafx.animation.Timeline timeline = new javafx.animation.Timeline();
        timeline.setCycleCount(20);

        javafx.animation.KeyFrame frame = new javafx.animation.KeyFrame(
            javafx.util.Duration.seconds(1),
            event -> {
                secondsRemaining[0]--;
                if (secondsRemaining[0] > 0) {
                    showError("Account temporarily locked. Please wait: " + secondsRemaining[0] + "s...");
                } else {
                    try {
                        customerDAO.resetFailedAttempts(customerId);
                    } catch (SQLException e) {
                        System.err.println("Failed to reset attempts: " + e.getMessage());
                    }
                    clearError();
                    enableKeypad();
                }
            }
        );

        timeline.getKeyFrames().add(frame);
        
        // Show the initial 20s message immediately
        showError("Account temporarily locked. Please wait: 20s...");
        timeline.play();
    }
}
