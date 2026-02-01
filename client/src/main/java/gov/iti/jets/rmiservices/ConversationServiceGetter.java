package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.ConversationService;

import java.rmi.NoSuchObjectException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class ConversationServiceGetter {
    private static ConversationService conversationService;

    private ConversationServiceGetter() {}

    public static ConversationService getConversationService() {
        if (conversationService == null) {
            lookupService();
        } else {
            try {
                // Call ping() to verify the server didn't restart
                // If ping() isn't in your interface yet, add it!
                conversationService.ping();
            } catch (RemoteException e) {
                System.out.println("ConversationService stub is stale. Re-acquiring...");
                lookupService();
            }
        }
        return conversationService;
    }

    private static void lookupService() {
        try {
            Registry registry = Registery.getRegisteryInstance();
            conversationService = (ConversationService) registry.lookup("ConversationService");
            System.out.println("Successfully acquired ConversationService stub.");
        } catch (RemoteException | NotBoundException e) {
            System.err.println("Failed to lookup ConversationService: " + e.getMessage());
            conversationService = null;
        }
    }
}