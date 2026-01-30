package gov.iti.jets.callbacks;

import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientConnectionImpl extends UnicastRemoteObject implements ClientConnection {
    String owner;
    public ClientConnectionImpl() throws RemoteException {
        super();
    }
    public ClientConnectionImpl(String owner) throws RemoteException {
        super();
        this.owner = owner;
    }
    @Override
    public void receivePrivateMessage(PrivateMessageDto messageDto) throws RemoteException {
        System.out.println(" message " + messageDto.getContent() + " recived from client " + messageDto.getSenderPhone());
    }

    @Override
    public void receiveGroupMessage(GroupMessageDto messageDto) throws RemoteException {
        System.out.println("owner " + owner + " received GroupMessage " + messageDto.getContent() + " from client " + messageDto.getSenderPhone());
    }
}
