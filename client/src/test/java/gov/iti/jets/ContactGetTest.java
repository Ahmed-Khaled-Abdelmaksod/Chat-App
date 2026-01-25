package gov.iti.jets;

import gov.iti.jets.dto.ContactDto;
import gov.iti.jets.exceptions.ServerStartException;
import gov.iti.jets.interfaces.contact.ContactServiceInt;
import gov.iti.jets.rmiservices.ContactServiceGetter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.rmi.RemoteException;
import java.util.List;

import static junit.framework.Assert.assertFalse;


public class ContactGetTest {

    private static ContactServiceInt contactService;

    @BeforeAll
    static void setUp() throws ServerStartException, InterruptedException {
        Server server = Server.getInstance();
        server.startServer();
        Thread.sleep(1000);

        contactService = ContactServiceGetter.getContactService();
    }



    @Test
    void ContactGet() throws RemoteException {
        List<ContactDto> contactDtos = contactService.getAllContacts(4L);
        for(ContactDto c: contactDtos){
            System.out.println(c);
        }
        assertFalse(contactDtos.isEmpty());

    }


// n

// now populate your JavaFX ListView or TableView

}
