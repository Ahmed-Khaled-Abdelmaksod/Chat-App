package gov.iti.jets.interfaces.admin;

import gov.iti.jets.enums.Gender;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Map;

public interface AdminServiceInt extends Remote {
    public long getAllUsersCount() throws RemoteException;
    public long getAllOnlineUsersCount() throws RemoteException;
    public long getAllGroupsCount() throws RemoteException;
    public void startServer() throws RemoteException;
    public void stopServer() throws RemoteException;
    public Map<String,Integer> getCountriesStats() throws RemoteException;
    public Map<Gender,Integer> getGenderStats() throws RemoteException;
}
