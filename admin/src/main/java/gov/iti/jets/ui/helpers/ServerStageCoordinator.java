package gov.iti.jets.ui.helpers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ServerStageCoordinator {

    private static ServerStageCoordinator instance;
    private Stage primaryStage;
    private final Map<String, Scene> scenes = new HashMap<>();

    private ServerStageCoordinator() {
    }

    public static ServerStageCoordinator getInstance() {
        if (instance == null) {
            instance = new ServerStageCoordinator();
        }
        return instance;
    }

    public void init(Stage stage) {
        this.primaryStage = stage;
    }

    public void switchToLogin() {
        try {
            loadAndSwitch("login", "/views/login.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void switchToDashboard() {
        try {
            loadAndSwitch("dashboard", "/views/dashboard.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void switchToStaffManagement() {
        try {
            loadAndSwitch("staff_management", "/views/staff_management.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void switchToResetPassword() {
        try {
            loadAndSwitch("reset_password", "/views/reset_password.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void switchToScene(String name, String fxmlPath) {
        try {
            loadAndSwitch(name, fxmlPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadAndSwitch(String name, String fxmlPath) throws IOException {
        if (primaryStage == null) {
            throw new IllegalStateException("ServerStageCoordinator not initialized.");
        }

        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));

        // Check if we already have a scene, if so, just swap the root to avoid
        // "flicker"
        if (primaryStage.getScene() == null) {
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            primaryStage.setScene(scene);
        } else {
            primaryStage.getScene().setRoot(root);
        }

        // Force the window to stay maximized
        primaryStage.setMaximized(true);
        primaryStage.show();
    }
}
