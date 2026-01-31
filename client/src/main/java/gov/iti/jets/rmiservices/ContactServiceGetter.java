package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.contact.ContactServiceInt;

import java.rmi.NoSuchObjectException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class ContactServiceGetter {

    private static ContactServiceInt contactService;

    private ContactServiceGetter() {
        // private constructor to prevent instantiation
    }

    public static ContactServiceInt getContactService() {
        if (contactService == null) {
            lookupService();
        } else {
            try {
                // We use ping() to verify the stub is still connected to a live skeleton
                // Ensure ping() is added to ContactServiceInt and ContactServiceImpl
                contactService.ping();
            } catch (RemoteException e) {
                System.out.println("ContactService stub is stale. Re-acquiring from Registry...");
                lookupService();
            }
        }
        return contactService;
    }

    private static void lookupService() {
        try {
            Registry registry = Registery.getRegisteryInstance();
            // Lookup the service by the name used in server rebind
            contactService = (ContactServiceInt) registry.lookup("ContactService");
            System.out.println("Successfully acquired ContactService stub.");
        } catch (RemoteException | NotBoundException e) {
            System.err.println("Failed to lookup ContactService: " + e.getMessage());
            contactService = null;
        }
    }
}