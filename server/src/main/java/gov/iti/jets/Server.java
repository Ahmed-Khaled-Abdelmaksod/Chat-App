package gov.iti.jets;

import gov.iti.jets.exceptions.ServerStopException;
import gov.iti.jets.interfaces.ConversationService;
import gov.iti.jets.rmiservices.*;

import java.rmi.NoSuchObjectException;
import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import gov.iti.jets.exceptions.ServerStartException;
import gov.iti.jets.service.UserService;

public class Server {
    private final static Server server;
    private int serverPort = 1099;
    private final List<Remote> servicesList;
    private boolean serverStatus;
    private boolean adminFlag = true;
    private AdminServiceImpl adminService;
    private ContactServiceImpl contactService;
    private AuthServiceImpl authService;
    private ChatServiceImpl chatService;
    private UserServiceImp userService;

    static {
        Server server1;
        try {
            server1 = new Server();
        } catch (RemoteException e) {
            e.printStackTrace();
            server1 = null;
        }
        server = server1;
    }
    private Server() throws RemoteException {
        servicesList = new ArrayList<>();
        serverStatus = false;
        adminService = new AdminServiceImpl();
        contactService = new ContactServiceImpl();
        chatService = new ChatServiceImpl();
        authService = new AuthServiceImpl();
        userService = UserServiceImp.getInstance();
    }

    public void startServer() throws ServerStartException{
        if(serverStatus){
            return;
        }
        makeServerOn();
        serverStatus = true;
    }
    public void stopServer() throws ServerStopException {
        if(!serverStatus) {
            return;
        }
        makeServerOff();
        serverStatus = false;
    }
    private void makeServerOn() throws ServerStartException {
        Registry registry = null;
        // TODO create objects from rmi services
        //TODO  add them to servicesList
        ConversationService conversationService = null;

        try {
            registry = LocateRegistry.createRegistry(serverPort);
            conversationService = new ConversationServiceImpl();
            if(adminFlag) {
                servicesList.add(adminService);
                servicesList.add(chatService);
                servicesList.add(contactService);

                adminFlag = false;
            }
            servicesList.add(authService);
            servicesList.add(userService);

            servicesList.add(conversationService);
            System.out.println("Registery created on port " + serverPort);
        }catch (RemoteException e) {
            System.out.println("Can't create the registery");
            try {
                registry = LocateRegistry.getRegistry(serverPort);
            } catch (RemoteException ex) {
                throw new ServerStartException("Server can't start because of it can't create the registry");
            }
        }
        // TODO use registry to rebind the services on the registry
        try {
            registry.rebind("AdminService",adminService);
            registry.rebind("ContactService",contactService);

            registry.rebind("AuthService",authService);
            registry.rebind("ChatService", chatService);
            registry.rebind("ConversationService",conversationService);
            registry.rebind("UserService",userService);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        System.out.println("Server is up on port " + serverPort);
    }
    private void makeServerOff() throws ServerStopException {
        try {
            Registry registry = LocateRegistry.getRegistry(serverPort);

            // 1. Unbind from Registry so clients can't find them
            for (String name : registry.list()) {
                if (!name.equals("AdminService")) {
                    registry.unbind(name);
                }
            }

            // 2. Kill the remote objects so they stop listening
            // We use an iterator to safely remove items while looping
            servicesList.removeIf(service -> {
                if (service != adminService) {
                    try {
                        UnicastRemoteObject.unexportObject(service, true);
                        return true;
                    } catch (NoSuchObjectException e) {
                        return true;
                    }
                }
                return false;
            });
            System.out.println("Registry.list : " + Arrays.toString(registry.list()));
            System.out.println("User services stopped. Admin remains active.");
        } catch (RemoteException | NotBoundException e) {
            throw new ServerStopException("Maintenance mode transition failed");
        }
    }
    public boolean getServerStatus() {
        return serverStatus;
    }

    public static void main(String[] args) {

        System.out.println("Hello, Server!");
        try {
            getInstance().startServer();

        } catch (ServerStartException e) {
            e.printStackTrace();
        }
    }
    public static Server getInstance() {
        return server;
    }
}
