package gov.iti.jets;

import gov.iti.jets.interfaces.Authentication.AuthServiceInt;
import gov.iti.jets.rmiservices.AuthServiceGetter;
import gov.iti.jets.callbacks.ClientConnectionImpl;
import gov.iti.jets.dto.ChatDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.interfaces.ConversationService;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.rmiservices.ConversationServiceGetter;
import gov.iti.jets.rmiservices.ServiceFactory;
import gov.iti.jets.util.StageCoordinator;
import javafx.application.Application;
import javafx.stage.Stage;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.List;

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
        // TODO: Disconnect from server, save state, etc.
    }

    public static void main(String[] args) {
        System.out.println("Starting JConnect Client...");
        testConversationService();
        launch(args);
    }
    static void testConversationService() {
        ConversationService conversationService = ConversationServiceGetter.getAdminService();
        PrivateMessageDto messageDto = new PrivateMessageDto();

        messageDto.setChatId(1L);
        messageDto.setReciverPhone("01022222222");
        messageDto.setContent("Ahmed Khaled is the best r2 man");
        messageDto.setSenderId(1L);
        messageDto.setSentAt(LocalDateTime.now());
        messageDto.setSenderPhone("01011111111");
        try {
            ClientConnection clientConnection = new ClientConnectionImpl();
            conversationService.registerClient("01022222222",clientConnection);
            conversationService.sendPrivateMessage(messageDto);
        } catch (RemoteException e) {
            System.err.println("Error in sending message");
        }
    }
}
