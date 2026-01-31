package gov.iti.jets.rmiservices;

import gov.iti.jets.Server;
import gov.iti.jets.dao.GroupChatsDao;
import gov.iti.jets.dao.GroupChatsDaoImpl;
import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import gov.iti.jets.dto.StatisticsDto;
import gov.iti.jets.enums.Gender;
import gov.iti.jets.exceptions.ServerStartException;
import gov.iti.jets.exceptions.ServerStopException;
import gov.iti.jets.interfaces.admin.AdminServiceInt;
import gov.iti.jets.util.OnlineUserManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.Map;

public class AdminServiceImpl extends UnicastRemoteObject implements AdminServiceInt {

    public AdminServiceImpl() throws RemoteException {

    }
    @Override
    public long getAllUsersCount() throws RemoteException {
        long count = 0;
        System.out.println("Get user count");
        UserDao userDao = UserDaoImpl.getInstance();
        try {
            count = userDao.getCount();
        } catch (SQLException e) {
            count = -1;
        }
        return count;
    }

    @Override
    public long getAllOnlineUsersCount() throws RemoteException {
        return OnlineUserManager.getInstance().getOnlineUsersCount();
    }

    @Override
    public long getAllGroupsCount() throws RemoteException {
        long count = 0;
        GroupChatsDao groupChatsDao = GroupChatsDaoImpl.getInstance();
        System.out.println("Get group count ");
        try {
            count = groupChatsDao.getCount();
        } catch (SQLException e) {
            count = -1;
            e.printStackTrace();
        }
        return count;
    }

    @Override
    public void startServer() throws RemoteException {
        Server server = Server.getInstance();
        try {
            server.startServer();
            System.out.println("Server on");
        } catch (ServerStartException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void stopServer() throws RemoteException {
        Server server = Server.getInstance();
        try {
            server.stopServer();
            System.out.println("Server off");
        } catch (ServerStopException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Map<String, Long> getCountriesStats() throws RemoteException {
        UserDao userDao = UserDaoImpl.getInstance();
        try {
            return userDao.getCountryCount();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Map.of();
    }

    @Override
    public Map<Gender, Long> getGenderStats() throws RemoteException {
        UserDao userDao = UserDaoImpl.getInstance();
        try {
            Map<Gender,Long> genderStats = userDao.getGenderCount();
            System.out.println(genderStats);
            return genderStats;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Map.of();
    }
    public StatisticsDto getStatistics() throws RemoteException{
        StatisticsDto statisticsDto = new StatisticsDto();

        statisticsDto.setAllUsersCount(getAllUsersCount());
        statisticsDto.setAllGroupCount(getAllGroupsCount());
        statisticsDto.setAllOnlineUserCount(OnlineUserManager.getInstance().getOnlineUsersCount());

        statisticsDto.setCountriesStats(getCountriesStats());
        statisticsDto.setGenderStats(getGenderStats());

        return statisticsDto;
    }
}
