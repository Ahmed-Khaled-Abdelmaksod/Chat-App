package gov.iti.jets.interfaces.clientcallbacks;

import gov.iti.jets.dto.AnnouncementDto;
import gov.iti.jets.dto.BaseMessageDto;
import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;

import gov.iti.jets.enums.UserStatus;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientConnection extends Remote {
    void receivePrivateMessage(BaseMessageDto messageDto) throws RemoteException;
    void receiveGroupMessage(GroupMessageDto messageDto) throws RemoteException;

    void receiveAnnouncement(AnnouncementDto announcementDto) throws RemoteException;


///    @param isOnlineOfflineEvent True if this is a login/logout, false for status change
    void receiveContactStatusUpdate(String contactPhone, String contactName, UserStatus newStatus,
            boolean isOnlineOfflineEvent) throws RemoteException;
}
