package gov.iti.jets.interfaces;

import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ConversationService extends Remote {
    void registerClient(String phone, ClientConnection client) throws RemoteException;
    void unregisterClient(String phone) throws RemoteException;
    void sendPrivateMessage(PrivateMessageDto messageDto) throws RemoteException;
    void ping() throws RemoteException;
}
