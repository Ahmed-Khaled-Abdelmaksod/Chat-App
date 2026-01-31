package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.Authentication.AuthServiceInt;
import gov.iti.jets.interfaces.User.UserServiceInt;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class UserServiceGetter {
    private static UserServiceInt userService ;
    private UserServiceGetter() {
    }
    public static UserServiceInt getUserService() {
        if (userService == null) {
            Registry registry = Registery.getRegisteryInstance();
            try {
                userService = (UserServiceInt) registry.lookup("UserService");
            } catch (RemoteException | NotBoundException e) {
                e.printStackTrace();
            }
        }
        return userService;
    }
}
