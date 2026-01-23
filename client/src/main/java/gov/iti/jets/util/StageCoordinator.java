package gov.iti.jets.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Singleton coordinator for stage/scene management.
 * Handles navigation between different views in the application.
 */
public class StageCoordinator {

    private static StageCoordinator instance;
    private Stage primaryStage;
    private Scene currentScene;
    private final Map<String, String> viewPaths;

    // View constants
    public static final String LOGIN_VIEW = "login";
    public static final String REGISTER_VIEW = "register";
    public static final String MAIN_CHAT_VIEW = "main_chat";

    private StageCoordinator() {
        viewPaths = new HashMap<>();
        initializeViewPaths();
    }

    public static synchronized StageCoordinator getInstance() {
        if (instance == null) {
            instance = new StageCoordinator();
        }
        return instance;
    }

    private void initializeViewPaths() {
        viewPaths.put(LOGIN_VIEW, "/views/auth/Login.fxml");
        viewPaths.put(REGISTER_VIEW, "/views/auth/Register.fxml");
        viewPaths.put(MAIN_CHAT_VIEW, "/views/chat/MainDashboard.fxml");
    }

    /**
     * Initialize the coordinator with the primary stage.
     * Must be called once during application startup.
     */
    public void init(Stage stage) {
        this.primaryStage = stage;
        configureStage();
    }

    private void configureStage() {
        primaryStage.setTitle("JConnect - Chat Application");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.setWidth(1000);
        primaryStage.setHeight(700);
        primaryStage.centerOnScreen();
    }

    /**
     * Navigate to a specific view by its identifier.
     * 
     * @param viewId The view identifier constant
     */
    public void switchToView(String viewId) {
        String fxmlPath = viewPaths.get(viewId);
        if (fxmlPath == null) {
            System.err.println("Unknown view: " + viewId);
            return;
        }
        loadView(fxmlPath);
    }

    /**
     * Load and display a view from FXML path.
     * 
     * @param fxmlPath Path to the FXML file
     */
    public void loadView(String fxmlPath) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                System.err.println("FXML not found: " + fxmlPath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            if (currentScene == null) {
                currentScene = new Scene(root);
                primaryStage.setScene(currentScene);
            } else {
                currentScene.setRoot(root);
            }

            // Apply global stylesheet
            applyStylesheets();

        } catch (IOException e) {
            System.err.println("Failed to load view: " + fxmlPath);
            e.printStackTrace();
        }
    }

    private void applyStylesheets() {
        currentScene.getStylesheets().clear();

        // Add global styles
        URL globalCss = getClass().getResource("/styles/global.css");
        if (globalCss != null) {
            currentScene.getStylesheets().add(globalCss.toExternalForm());
        }

        // Add auth styles
        URL authCss = getClass().getResource("/styles/auth.css");
        if (authCss != null) {
            currentScene.getStylesheets().add(authCss.toExternalForm());
        }

        // Add chat/dashboard styles
        URL chatCss = getClass().getResource("/styles/chat.css");
        if (chatCss != null) {
            currentScene.getStylesheets().add(chatCss.toExternalForm());
        }
    }

    /**
     * Show the primary stage.
     */
    public void show() {
        primaryStage.show();
    }

    /**
     * Get the primary stage.
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Get the current scene.
     */
    public Scene getCurrentScene() {
        return currentScene;
    }
}
