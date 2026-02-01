package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.admin.AdminAuthServiceInt;
import gov.iti.jets.interfaces.admin.AdminServiceInt;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class AdminAuthServiceGetter {
    private static AdminAuthServiceInt adminAuthService;

    private AdminAuthServiceGetter() {

    }
    public static AdminAuthServiceInt getAdminAuthService() {
        if(adminAuthService == null) {
            Registry registry = Registery.getRegisteryInstance();
            try {
                adminAuthService = (AdminAuthServiceInt) registry.lookup("AdminAuthService");
            } catch (RemoteException | NotBoundException e) {
                e.printStackTrace();
            }
        }
        return adminAuthService;
    }
}
