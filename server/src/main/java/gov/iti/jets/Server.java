package gov.iti.jets;

import gov.iti.jets.exceptions.ServerStopException;
import gov.iti.jets.interfaces.ConversationService;
import gov.iti.jets.interfaces.InvitationService;
import gov.iti.jets.interfaces.admin.AdminAuthServiceInt;
import gov.iti.jets.interfaces.admin.AnnouncementServiceInt;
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
    private ConversationService conversationService;
    private AdminAuthServiceInt adminAuthService;
    private AnnouncementServiceInt announcementService;
    private AdminAuthServiceInt adminAuthService;;
    private InvitationService invitationService;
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
        conversationService = new ConversationServiceImpl();
        adminAuthService = new AdminAuthServiceImpl();
        announcementService = new AnnouncementServiceImpl();
        invitationService =  new InvitationServiceImpl();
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
        try {
            try {
                registry = LocateRegistry.createRegistry(serverPort);
            } catch (RemoteException e) {
                registry = LocateRegistry.getRegistry(serverPort);
            }

            // --- CRITICAL FIX: RE-EXPORTING ---
            // If the service was unexported, it must be exported again before rebinding.
            // We do this for all services except the ones we didn't unexport (Admin)
            exportServiceIfNecessary(chatService);
            exportServiceIfNecessary(authService);
            exportServiceIfNecessary(conversationService);
            exportServiceIfNecessary(userService);
            exportServiceIfNecessary(contactService);
            servicesList.clear();
            servicesList.addAll(List.of(adminService, adminAuthService, chatService, authService, conversationService,userService,contactService,announcementService));

            // Rebind everything
            registry.rebind("AdminService", adminService);
            registry.rebind("AuthService", authService);
            registry.rebind("AnnouncementService",announcementService);
            registry.rebind("ChatService", chatService);
            registry.rebind("ConversationService", conversationService);
            registry.rebind("AdminAuthService", adminAuthService);
            registry.rebind("ContactService",contactService);
            registry.rebind("ConversationService",conversationService);
            registry.rebind("UserService",userService);
            registry.rebind("InvitationService",invitationService);

            System.out.println("Server is up and services are re-exported.");
        } catch (RemoteException e) {
            throw new ServerStartException("Failed to re-bind services: " + e.getMessage());
        }
        System.out.println("Server is up on port " + serverPort);
    }
    private void exportServiceIfNecessary(Remote service) throws RemoteException {
        try {

            UnicastRemoteObject.toStub(service);
        } catch (NoSuchObjectException e) {

            UnicastRemoteObject.exportObject(service, 0);
        }
    }
    private void makeServerOff() throws ServerStopException {
        try {
            Registry registry = LocateRegistry.getRegistry(serverPort);

            // 1. Unbind from Registry so clients can't find them
            for (String name : registry.list()) {
                if (!name.equals("AdminService") && !name.equals("AdminAuthService") && !name.equals("AnnouncementService")) {
                    registry.unbind(name);
                }
            }

            // 2. Kill the remote objects so they stop listening
            // We use an iterator to safely remove items while looping
            servicesList.removeIf(service -> {
                if (service != adminService && service != adminAuthService && service != announcementService) {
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
