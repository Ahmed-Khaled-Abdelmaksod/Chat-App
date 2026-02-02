package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.InvitationService;
import gov.iti.jets.interfaces.contact.ContactServiceInt;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class InvitationServiceGetter {
    private static InvitationService invitationService;
    private InvitationServiceGetter(){

    }
    public static InvitationService getInvitationService(){
        if(invitationService == null){
            lookupService();
        }
        else{
            try {
                // We use ping() to verify the stub is still connected to a live skeleton
                // Ensure ping() is added to ContactServiceInt and ContactServiceImpl
                invitationService.ping();
            } catch (RemoteException e) {
                System.out.println("InvitationService stub is stale. Re-acquiring from Registry...");
                lookupService();
            }
        }

        return invitationService;
    }


    private static void lookupService() {
        try {
            Registry registry = Registery.getRegisteryInstance();
            // Lookup the service by the name used in server rebind
            invitationService = (InvitationService) registry.lookup("InvitationService");
            System.out.println("Successfully acquired InvitationService stub.");
        } catch (RemoteException | NotBoundException e) {
            System.err.println("Failed to lookup InvitationService: " + e.getMessage());
            invitationService = null;
        }
    }

}
