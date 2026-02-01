package gov.iti.jets.rmiservices;

import gov.iti.jets.dao.AnnouncementDao;
import gov.iti.jets.dao.AnnouncementDaoImpl;
import gov.iti.jets.dto.AnnouncementDto;
import gov.iti.jets.interfaces.admin.AnnouncementServiceInt;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import gov.iti.jets.mapper.AnnouncmentMapper;
import gov.iti.jets.util.OnlineUserManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class AnnouncementServiceImpl extends UnicastRemoteObject implements AnnouncementServiceInt {
    public AnnouncementServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public void sendAnnounccement(AnnouncementDto announcementDto) throws RemoteException {
        System.out.println("sending announcement");
        AnnouncementDao announcementDao = AnnouncementDaoImpl.getInstance();
        Map<String,ClientConnection> onlineUsers = OnlineUserManager.getInstance().getOnlineUsers();
        Long id = announcementDao.create(AnnouncmentMapper.toEntity(announcementDto));
        if(id != null) {
            announcementDto.setAnnouncementId(id);
        }
        onlineUsers.entrySet().parallelStream().forEach(
                entry -> {
                    ClientConnection clientConnection = entry.getValue();;
                    try {
                        clientConnection.receiveAnnouncement(announcementDto);
                    } catch (RemoteException e) {
                        System.err.println("Removing client: " + entry.getKey());
                        onlineUsers.remove(entry.getKey());
                    }
                }
        );

    }
}
