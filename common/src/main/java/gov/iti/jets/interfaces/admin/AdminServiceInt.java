package gov.iti.jets.interfaces.admin;

import gov.iti.jets.dto.StatisticsDto;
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
    public Map<String,Long> getCountriesStats() throws RemoteException;
    public Map<Gender,Long> getGenderStats() throws RemoteException;
    public StatisticsDto getStatistics() throws RemoteException;
}
