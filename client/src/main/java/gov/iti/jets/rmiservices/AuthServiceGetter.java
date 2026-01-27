package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.Authentication.AuthServiceInt;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class AuthServiceGetter {
    private static AuthServiceInt authService ;
    private AuthServiceGetter() {

    }
    public static AuthServiceInt getAuthService() {
        if (authService == null) {
            Registry registry = Registery.getRegisteryInstance();
            try {
                authService = (AuthServiceInt) registry.lookup("AuthService");
            } catch (RemoteException | NotBoundException e) {
                e.printStackTrace();
            }
        }
        return authService;
    }
}
