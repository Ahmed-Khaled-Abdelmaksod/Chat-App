package gov.iti.jets;

import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.dto.*;
import gov.iti.jets.interfaces.Authentication.AuthServiceInt;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.rmiservices.AuthServiceGetter;
import gov.iti.jets.rmiservices.ConversationServiceGetter;
import gov.iti.jets.rmiservices.ServiceFactory;
import gov.iti.jets.util.ConfigManager;
import gov.iti.jets.util.NotificationsManager;
import gov.iti.jets.util.StageCoordinator;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;
import java.sql.SQLException;

/**
 * JConnect Chat Application - Client Entry Point.
 * A modern JavaFX-based chat client application.
 */
public class Client extends Application {

    @Override
    public void start(Stage primaryStage) {

        // Initialize Network Connection
        try {
            ServiceFactory.getInstance().initializeConnection();
        } catch (RemoteException e) {
            System.err.println("Fatal Error: Could not connect to server.");
             e.printStackTrace();
            // Optional: Show Alert
            return;
        }
        // Initialize the stage coordinator
        StageCoordinator coordinator = StageCoordinator.getInstance();
        coordinator.init(primaryStage);
        // Init configration manager
        ConfigManager.init();
        String phone = ConfigManager.findAvailableSession();
        if(phone != null) {
            String password = ConfigManager.getSavedPassword(phone);
            AuthServiceInt authService = AuthServiceGetter.getAuthService();
            LoginDto loginDto = new LoginDto(phone,password);
            try {
                UserDto userDto = authService.Login(loginDto);
                if(userDto != null) {
                    UserSession.getInstance().setAll(userDto);
                    String url = FileUtil.saveProfilePicture(userDto.getPicture());
                    UserSession.getInstance().setProfilePictureUrl(url);
                    ConfigManager.updateState(phone,null,true,true);
                    StageCoordinator.getInstance()
                            .switchToView(StageCoordinator.MAIN_CHAT_VIEW);
                }else {
                    NotificationsManager.showNotification("Login failed",
                            "failed to login with phone " + phone + "\n please try again.");
                    coordinator.switchToView(StageCoordinator.LOGIN_VIEW);
                }
            } catch (RemoteException e) {
                System.err.println("Failed to login due to remote exception");
                System.err.println(e.getMessage());
                e.printStackTrace();
            } catch (IOException e) {
                System.err.println("Failed to load the image");
                e.printStackTrace();
            }
        }else {
            // Start with the login view
            coordinator.switchToView(StageCoordinator.LOGIN_VIEW);
        }

        // Show the application
        coordinator.show();
    }

    @Override
    public void stop() {
        // Cleanup resources when application closes
        System.out.println("JConnect Client shutting down...");

        try {
            String phone = UserSession.getInstance().getPhoneNumber();
            // store the session
            if (phone != null && !phone.isEmpty()) {
                ConfigManager.updateState(phone, null, true, false);
                gov.iti.jets.interfaces.ConversationService conversationService = ConversationServiceGetter
                        .getConversationService();
                if (conversationService != null) {
                    conversationService.unregisterClient(phone);
                    System.out.println("Unregistered client: " + phone);
                }
            }
        } catch (Exception e) {
            System.err.println("Error unregistering client: " + e.getMessage());
        }
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.exit(0);
    }

    public static void main(String[] args) throws SQLException, RemoteException {
        System.out.println("Starting JConnect Client...");
        launch(args);
    }
}
