package gov.iti.jets.rmiservices;

import gov.iti.jets.enums.Gender;
import gov.iti.jets.interfaces.admin.AdminServiceInt;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;

public class AdminServiceImpl extends UnicastRemoteObject implements AdminServiceInt {

    public AdminServiceImpl() throws RemoteException {

    }
    @Override
    public long getAllUsersCount() throws RemoteException {
        System.out.println("Get user count");
        return 0;
    }

    @Override
    public long getAllOnlineUsersCount() throws RemoteException {
        return 0;
    }

    @Override
    public long getAllGroupsCount() throws RemoteException {
        return 0;
    }

    @Override
    public boolean startServer() throws RemoteException {
        return false;
    }

    @Override
    public boolean stopServer() throws RemoteException {
        return false;
    }

    @Override
    public Map<String, Integer> getCountriesStats() throws RemoteException {
        return Map.of();
    }

    @Override
    public Map<Gender, Integer> getGenderStats() throws RemoteException {
        return Map.of();
    }
}
