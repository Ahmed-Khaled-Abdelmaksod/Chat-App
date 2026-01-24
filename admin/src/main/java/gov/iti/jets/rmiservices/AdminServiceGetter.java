package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.admin.AdminServiceInt;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class AdminServiceGetter {
    private static AdminServiceInt adminService;

    private AdminServiceGetter() {

    }
    public static AdminServiceInt getAdminService() {
        if(adminService == null) {
            Registry registry = Registery.getRegisteryInstance();
            try {
                adminService = (AdminServiceInt) registry.lookup("AdminService");
            } catch (RemoteException | NotBoundException e) {
                e.printStackTrace();
            }
        }
        return adminService;
    }
}
