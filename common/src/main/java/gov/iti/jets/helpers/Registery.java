package gov.iti.jets.helpers;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Registery {
    private static Registry registry;
    private static int port = 1099;
    public static Registry getRegisteryInstance() {
        if(registry == null) {
            try {
                registry = LocateRegistry.getRegistry(IPGetter.ipAddr,port);
                System.out.println("Registry object has been obtained on port " + port+" , Address : " + IPGetter.ipAddr);
                return registry;
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
        return registry;
    }
}
