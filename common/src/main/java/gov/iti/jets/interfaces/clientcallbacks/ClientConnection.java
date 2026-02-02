package gov.iti.jets.interfaces.clientcallbacks;

import gov.iti.jets.dto.AnnouncementDto;
import gov.iti.jets.dto.BaseMessageDto;
import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientConnection extends Remote {
    void receivePrivateMessage(BaseMessageDto messageDto) throws RemoteException;
    void receiveGroupMessage(GroupMessageDto messageDto) throws RemoteException;

    void receiveAnnouncement(AnnouncementDto announcementDto) throws RemoteException;
}
