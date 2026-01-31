package gov.iti.jets;

import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.callbacks.ClientConnectionImpl;
//import gov.iti.jets.dto.ChatDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.interfaces.ConversationService;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.rmiservices.ConversationServiceGetter;
import gov.iti.jets.rmiservices.ServiceFactory;
//import gov.iti.jets.dto.ContactDto;
//import gov.iti.jets.exceptions.ServerStartException;
//import gov.iti.jets.interfaces.contact.ContactServiceInt;
//import gov.iti.jets.rmiservices.ContactServiceGetter;
import gov.iti.jets.util.StageCoordinator;
import javafx.application.Application;
import javafx.stage.Stage;

import java.rmi.RemoteException;

//import java.rmi.RemoteException;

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

        // Start with the login view
        coordinator.switchToView(StageCoordinator.LOGIN_VIEW);

        // Show the application
        coordinator.show();
    }

    @Override
    public void stop() {
        // Cleanup resources when application closes
        System.out.println("JConnect Client shutting down...");
        try {
            String phone = UserSession.getInstance().getPhoneNumber();
            if (phone != null && !phone.isEmpty()) {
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
        System.exit(0);
    }

    public static void main(String[] args) {
        System.out.println("Starting JConnect Client...");
        launch(args);
    }
}
