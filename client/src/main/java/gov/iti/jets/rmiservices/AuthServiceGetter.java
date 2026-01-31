package gov.iti.jets.rmiservices;

import gov.iti.jets.interfaces.Authentication.AuthServiceInt;
import java.rmi.NoSuchObjectException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class AuthServiceGetter {
    private static AuthServiceInt authService;
    private static final String SERVICE_NAME = "AuthService";
    private static final String HOST = "localhost";
    private static final int PORT = 1099;

    private AuthServiceGetter() {}

    public static AuthServiceInt getAuthService() {
        if (authService == null) {
            lookupService();
        } else {
            try {
                // "Ping" the server with a lightweight method call
                // to check if the stub is still valid
                authService.ping();
            } catch (RemoteException e) {
                // If we get an exception, the server likely restarted.
                // Re-fetch the fresh stub from the registry.
                System.out.println("Detected stale RMI stub. Re-acquiring " + SERVICE_NAME);
                lookupService();
            }
        }
        return authService;
    }

    private static void lookupService() {
        try {
            Registry registry = LocateRegistry.getRegistry(HOST, PORT);
            authService = (AuthServiceInt) registry.lookup(SERVICE_NAME);
            System.out.println("Successfully acquired " + SERVICE_NAME + " stub.");
        } catch (Exception e) {
            System.err.println("Failed to lookup " + SERVICE_NAME + ": " + e.getMessage());
            authService = null; // Ensure it stays null so we try again next time
        }
    }
}