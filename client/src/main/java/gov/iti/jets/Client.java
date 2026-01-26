package gov.iti.jets;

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
    //private static  ContactServiceInt contactService;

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
        ContactServiceInt contactService = ContactServiceGetter.getContactService();
//        if(contactService == null) {
//            System.out.println("Service is null");
//        }
//        else{
//            System.out.println("Service is not null");
//
//        }
        List<ContactDto> contactDtos = contactService.getAllContacts(4L);
        for(ContactDto c: contactDtos){
            System.out.println(c);
        }
        System.out.println("Starting JConnect Client...");

        launch(args);
    }
}
