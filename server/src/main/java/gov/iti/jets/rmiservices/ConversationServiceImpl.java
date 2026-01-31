package gov.iti.jets.rmiservices;

import gov.iti.jets.dao.ContactMessageDaoImpl;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.interfaces.ConversationService;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import gov.iti.jets.mapper.ContactMessageMapper;
import gov.iti.jets.util.OnlineUserManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;

public class ConversationServiceImpl extends UnicastRemoteObject implements ConversationService {
    public ConversationServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public void registerClient(String phone, ClientConnection client) throws RemoteException {
        OnlineUserManager.getInstance().insertClient(phone,client);
    }

    @Override
    public void unregisterClient(String phone) throws RemoteException {
        OnlineUserManager.getInstance().removeClient(phone);
    }

    @Override
    public void sendPrivateMessage(PrivateMessageDto messageDto) throws RemoteException {
        ClientConnection receiver = OnlineUserManager.getInstance().getClient(messageDto.getReciverPhone());
        if(receiver != null) {
            receiver.receivePrivateMessage(messageDto);
        }
        ContactMessage contactMessage = ContactMessageMapper.toEntity(messageDto);
        try {
            ContactMessageDaoImpl.getInstance().save(contactMessage);
        } catch (SQLException e) {
            System.err.println("Error in database in saving a contact message method");
        }
    }

    @Override
    public void ping() throws RemoteException {

    }
}
