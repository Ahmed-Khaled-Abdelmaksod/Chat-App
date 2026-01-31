package gov.iti.jets.interfaces;

import gov.iti.jets.dto.ChatDto;
import gov.iti.jets.dto.PrivateMessageDto;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ChatServiceInt extends Remote {
    List<ChatDto> getAllChats(long userId) throws RemoteException;

    List<PrivateMessageDto> getMessagesByChatId(long chatId, long requesterId) throws RemoteException;

    ChatDto getOrCreateChat(long userId, long contactId) throws RemoteException;
}
