package gov.iti.jets.rmiservices;

import gov.iti.jets.interfaces.ChatServiceInt;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Singleton ServiceFactory to manage RMI connections and service retrieval.
 * This class acts as the centralized point for accessing all remote services.
 */
public class ServiceFactory {

    private static ServiceFactory instance;
    private Registry registry;

    // Cached Service Stubs
    private ChatServiceInt chatService;

    // Connection Configuration
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 1099;

    private ServiceFactory() {
        // Private constructor for Singleton
    }

    public static synchronized ServiceFactory getInstance() {
        if (instance == null) {
            instance = new ServiceFactory();
        }
        return instance;
    }

    /**
     * Initializes the connection to the RMI Registry.
     * Should be called at application startup.
     */
    public void initializeConnection(String host, int port) throws RemoteException {
        try {
            if (registry == null) {
                registry = LocateRegistry.getRegistry(host, port);
                registry.list();
                System.out.println("Connected to RMI Registry at " + host + ":" + port);
            }
        } catch (RemoteException e) {
            System.err.println("Failed to connect to RMI Registry: " + e.getMessage());
            throw e;
        }
    }

    public void initializeConnection() throws RemoteException {
        initializeConnection(DEFAULT_HOST, DEFAULT_PORT);
    }


    public ChatServiceInt getChatService() throws RemoteException, NotBoundException {
        if (chatService == null) {
            if (registry == null) {
                throw new RemoteException("Registry not initialized. Call initializeConnection() first.");
            }
            chatService = (ChatServiceInt) registry.lookup("ChatService");
        }
        return chatService;
    }

    // TODO: Add getters for other services (e.g., AuthService, AdminService) here.
    // public LoginServiceInt getLoginService() { ... }

}
