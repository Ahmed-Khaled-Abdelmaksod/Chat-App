package gov.iti.jets.interfaces.admin;

import gov.iti.jets.dto.AnnouncementDto;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AnnouncementServiceInt extends Remote {
    void sendAnnounccement(AnnouncementDto announcementDto) throws RemoteException;
}