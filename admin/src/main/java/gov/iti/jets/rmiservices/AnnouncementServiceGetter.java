package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.admin.AdminServiceInt;
import gov.iti.jets.interfaces.admin.AnnouncementServiceInt;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class AnnouncementServiceGetter {
    private static AnnouncementServiceInt announcementService;

    private AnnouncementServiceGetter() {

    }
    public static AnnouncementServiceInt getAnnouncementService() {
        if(announcementService == null) {
            Registry registry = Registery.getRegisteryInstance();
            try {
                announcementService = (AnnouncementServiceInt) registry.lookup("AnnouncementService");
            } catch (RemoteException | NotBoundException e) {
                e.printStackTrace();
            }
        }
        return announcementService;
    }
}
