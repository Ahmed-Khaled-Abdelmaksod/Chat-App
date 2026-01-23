package gov.iti.jets;

import gov.iti.jets.rmiservices.AdminServiceImpl;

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

public class Server {
    private final static Server server;
    private int serverPort = 1099;
    private final List<Remote> servicesList;
    private boolean serverStatus;
    static {
        server = new Server();
    }
    private Server() {
        servicesList = new ArrayList<>();
        serverStatus = false;
    }

    public void startServer() {
        if(serverStatus){
            return;
        }
        makeServerOn();
        serverStatus = true;
    }
    public void stopServer() {
        if(!serverStatus) {
            return;
        }
        makeServerOff();
        serverStatus = false;
    }
    private void makeServerOn() {
        Registry registry = null;

        try {
            // TODO create objects from rmi services
            //TODO  add them to servicesList
            AdminServiceImpl adminService = new AdminServiceImpl();
            servicesList.add(adminService);
            try {
                registry = LocateRegistry.createRegistry(serverPort);
                System.out.println("Registery created on port " + serverPort);
            }catch (RemoteException e) {
                System.out.println("Can't create the registery");
            }
            // TODO use registry to rebind the services on the registry
            registry.rebind("AdminService",adminService);
            System.out.println("Server is up on port " + serverPort);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }
    private void makeServerOff() {
        servicesList.forEach(
                service -> {
                    try {
                        UnicastRemoteObject.unexportObject(service,true);
                    } catch (NoSuchObjectException e) {
                        e.printStackTrace();
                    }
                }
        );
        servicesList.clear();
        try {
            Registry registry = LocateRegistry.getRegistry(serverPort);
            for(String s : registry.list()) {
                registry.unbind(s);
            }
            System.out.println("Registery list : " + Arrays.toString(registry.list()));

        } catch (RemoteException  | NotBoundException e) {
            e.printStackTrace();
        }
        System.out.println("Server is not up and running on port " + serverPort);
    }

    public boolean getServerStatus() {
        return serverStatus;
    }

    public static void main(String[] args) {

        System.out.println("Hello, Server!");
        getInstance().startServer();
    }
    public static Server getInstance() {
        return server;
    }
}
