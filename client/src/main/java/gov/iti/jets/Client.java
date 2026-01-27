package gov.iti.jets;

import gov.iti.jets.interfaces.Authentication.AuthServiceInt;
import gov.iti.jets.rmiservices.AuthServiceGetter;
import gov.iti.jets.util.StageCoordinator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JConnect Chat Application - Client Entry Point.
 * A modern JavaFX-based chat client application.
 */
public class Client extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize the stage coordinator
        StageCoordinator coordinator = StageCoordinator.getInstance();
        coordinator.init(primaryStage);

        // Start with the login view
        coordinator.switchToView(StageCoordinator.LOGIN_VIEW);

        // Show the application
        coordinator.show();
    }

    @Override
    public void stop() {
        // Cleanup resources when application closes
        System.out.println("JConnect Client shutting down...");
        // TODO: Disconnect from server, save state, etc.
    }

    public static void main(String[] args) {
        System.out.println("Starting JConnect Client...");

        launch(args);
    }
}
