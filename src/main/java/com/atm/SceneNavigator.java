package com.atm;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Centralises all screen-navigation logic.
 *
 * Usage pattern:
 *   // Navigate without needing the controller:
 *   SceneNavigator.navigateTo("/fxml/main_menu.fxml");
 *
 *   // Navigate AND configure the new controller before it is shown:
 *   ResultController ctrl = SceneNavigator.loadAndNavigate("/fxml/result.fxml");
 *   ctrl.initData(result, "WITHDRAWAL");
 *
 * On the first call, a new Scene (480 × 780) is created and set on the primary
 * stage. Subsequent calls reuse the Scene and just swap its root node, which
 * avoids the overhead of Scene construction and keeps the window size stable.
 */
public class SceneNavigator {

    public static final int  WINDOW_WIDTH  = 480;
    public static final int  WINDOW_HEIGHT = 780;

    private static Stage primaryStage;

    private SceneNavigator() {}

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    // ── Navigate (no controller access needed) ────────────────────────────────

    public static void navigateTo(String fxmlPath) {
        loadAndNavigate(fxmlPath);   // return value ignored
    }

    // ── Navigate + return typed controller ────────────────────────────────────

    @SuppressWarnings("unchecked")
    public static <T> T loadAndNavigate(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    SceneNavigator.class.getResource(fxmlPath));
            Parent root = loader.load();

            if (primaryStage.getScene() == null) {
                primaryStage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
            } else {
                primaryStage.getScene().setRoot(root);
            }
            return loader.getController();

        } catch (IOException e) {
            throw new RuntimeException("Failed to load screen: " + fxmlPath, e);
        }
    }
}
