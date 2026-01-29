package gov.iti.jets;

import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.interfaces.Authentication.AuthServiceInt;
import gov.iti.jets.rmiservices.AuthServiceGetter;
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
import gov.iti.jets.dto.ContactDto;
import gov.iti.jets.interfaces.contact.ContactServiceInt;
import gov.iti.jets.rmiservices.ContactServiceGetter;
import gov.iti.jets.util.StageCoordinator;
import javafx.application.Application;
import javafx.stage.Stage;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.List;

//import java.rmi.RemoteException;
import java.rmi.RemoteException;
import java.sql.SQLException;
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

//    static void setUp() throws ServerStartException, InterruptedException {
//        contactService = ContactServiceGetter.getContactService();
//    }
//
//
//    void ContactGet() throws RemoteException {
//        List<ContactDto> contactDtos = contactService.getAllContacts(4L);
//        for(ContactDto c: contactDtos){
//            System.out.println(c);
//        }
//    }

    public static void main(String[] args) throws RemoteException, SQLException {
//        ContactServiceInt contactService = ContactServiceGetter.getContactService();
//        List<ContactDto> contactDtos = contactService.getAllContacts(4L);
//        for(ContactDto c: contactDtos){
//            System.out.println(c);
//        }
//        if(contactService == null) {
//            System.out.println("Service is null");
//        }
//        else{
//            System.out.println("Service is not null");
//        }

        System.out.println("Starting JConnect Client...");
        //testConversationService();
        testGroupConversationService();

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
    static void testGroupConversationService() {

        System.out.println("Test started");
        ConversationService conversationService = ConversationServiceGetter.getAdminService();
        GroupMessageDto messageDto = new GroupMessageDto();

        messageDto.setSenderId(18L);
        messageDto.setGroupChatId(1L);
        messageDto.setContent("Sarah Sameh is saying Hi");
        messageDto.setSentAt(LocalDateTime.now());
        messageDto.setSenderPhone("01205308696");
        try {
            conversationService.registerClient("01011141111", new ClientConnectionImpl("Youssef"));
            conversationService.registerClient("01022223222", new ClientConnectionImpl("Olivia"));
            conversationService.registerClient("01033333433", new ClientConnectionImpl("Noureen"));
            System.out.println("Test started 1");
            conversationService.sendGroupMessage(messageDto);
            System.out.println("Test started 2");

        } catch (RemoteException e) {
            System.err.println("Error in sending message");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
