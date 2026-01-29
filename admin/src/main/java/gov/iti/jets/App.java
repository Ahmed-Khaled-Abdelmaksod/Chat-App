package gov.iti.jets;

import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("JConnect Admin");

        ServerStageCoordinator coordinator = ServerStageCoordinator.getInstance();
        coordinator.init(primaryStage);

        primaryStage.setMaximized(true);
        primaryStage.setMinWidth(1280);
        primaryStage.setMinHeight(800);

        coordinator.switchToLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
