package com.atm;

import com.atm.db.AtmDAO;
import com.atm.db.DatabaseConnection;
import javafx.application.Application;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * JavaFX Application entry point.
 *
 * Startup sequence:
 *   1. DatabaseConnection singleton is initialised → atm.db created + seeded
 *   2. ATM_MACHINE row is loaded into the AtmMachine singleton
 *   3. The primary stage is configured and the login screen is shown
 *
 * On shutdown:
 *   - The SQLite connection is closed cleanly via DatabaseConnection.close()
 *
 * Class diagram: ATM.startSimulation() is modelled here.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // ── 1. Initialise DB (Singleton) — creates atm.db, seeds data ─────────
        //    DatabaseConnection.getInstance() triggers schema creation + seeding
        try {
            new AtmDAO().loadAtmMachine();
        } catch (SQLException e) {
            System.err.println("[WARN] Could not load ATM machine from DB: " + e.getMessage());
        }

        // ── 2. Configure primary stage ─────────────────────────────────────────
        primaryStage.setTitle("ATM Simulation");
        primaryStage.setResizable(false);
        primaryStage.setWidth(SceneNavigator.WINDOW_WIDTH);
        primaryStage.setHeight(SceneNavigator.WINDOW_HEIGHT);

        // ── 3. Register stage with navigator and show login screen ─────────────
        SceneNavigator.setPrimaryStage(primaryStage);
        SceneNavigator.navigateTo("/fxml/login.fxml");

        primaryStage.show();
    }

    @Override
    public void stop() {
        // Clean shutdown: close the SQLite connection
        DatabaseConnection.getInstance().close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
