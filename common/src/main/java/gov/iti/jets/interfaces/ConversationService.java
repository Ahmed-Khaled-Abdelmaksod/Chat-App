package gov.iti.jets.interfaces;

import gov.iti.jets.dto.AttachmentDto;
import gov.iti.jets.dto.GroupChatDto;
import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;

public interface ConversationService extends Remote {
    void registerClient(String phone, ClientConnection client) throws RemoteException;
    void unregisterClient(String phone) throws RemoteException;
    void sendPrivateMessage(PrivateMessageDto messageDto) throws RemoteException;
    void sendGroupMessage(GroupMessageDto groupMessageDto) throws RemoteException, SQLException;
    void ping() throws RemoteException;
    Long createGroup(GroupChatDto groupChatDto) throws RemoteException, SQLException;

    void updateMyStatus(String phone, UserStatus newStatus) throws RemoteException;
}
