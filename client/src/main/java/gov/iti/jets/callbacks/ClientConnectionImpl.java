package gov.iti.jets.callbacks;

import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientConnectionImpl extends UnicastRemoteObject implements ClientConnection {
    public ClientConnectionImpl() throws RemoteException {
        super();
    }

    @Override
    public void receivePrivateMessage(PrivateMessageDto messageDto) throws RemoteException {
        System.out.println("message " + messageDto.getContent() + " recived from client " + messageDto.getSenderPhone());
    }
}
