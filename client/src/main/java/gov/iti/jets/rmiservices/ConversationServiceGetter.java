package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.ConversationService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class ConversationServiceGetter {
    private static ConversationService conversationService;

    private ConversationServiceGetter() {

    }
    public static ConversationService getConversationService() {
        if(conversationService == null) {
            Registry registry = Registery.getRegisteryInstance();
            try {
                conversationService = (ConversationService) registry.lookup("ConversationService");
            } catch (RemoteException | NotBoundException e) {
                e.printStackTrace();
            }
        }
        return conversationService;
    }
}
