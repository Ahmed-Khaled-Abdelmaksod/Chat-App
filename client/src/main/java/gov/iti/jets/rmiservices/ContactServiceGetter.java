package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.contact.ContactServiceInt;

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
            Registry registry = Registery.getRegisteryInstance(); // get the RMI registry
            try {
                // Lookup the service by the name used in server rebind
                contactService = (ContactServiceInt) registry.lookup("ContactService");

            } catch (RemoteException | NotBoundException e) {
                e.printStackTrace();
            }
        }
        return contactService;
    }
}
