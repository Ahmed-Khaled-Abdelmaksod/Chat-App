package gov.iti.jets.rmiservices;

import gov.iti.jets.helpers.Registery;
import gov.iti.jets.interfaces.User.UserServiceInt;

import java.rmi.NoSuchObjectException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;

public class UserServiceGetter {
    private static UserServiceInt userService;

    private UserServiceGetter() {
        // private constructor to prevent instantiation
    }

    public static UserServiceInt getUserService() {
        if (userService == null) {
            lookupService();
        } else {
            try {
                // We "poke" the server to ensure the stub is still valid
                // Make sure to add 'void ping() throws RemoteException' to UserServiceInt
                userService.ping();
            } catch (RemoteException e) {
                System.out.println("UserService stub is stale (Server likely restarted). Re-acquiring...");
                lookupService();
            }
        }
        return userService;
    }

    private static void lookupService() {
        try {
            Registry registry = Registery.getRegisteryInstance();
            // Lookup the service by the name used in your Server's rebind logic
            userService = (UserServiceInt) registry.lookup("UserService");
            System.out.println("Successfully acquired UserService stub.");
        } catch (RemoteException | NotBoundException e) {
            System.err.println("Failed to lookup UserService: " + e.getMessage());
            userService = null; // Stay null so we can try again on the next call
        }
    }
}