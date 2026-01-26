package gov.iti.jets.interfaces;

import gov.iti.jets.dto.ChatDto;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ChatServiceInt extends Remote {
    List<ChatDto> getAllChats(long userId) throws RemoteException;
}
