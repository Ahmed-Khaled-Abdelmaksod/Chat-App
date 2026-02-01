package gov.iti.jets.util;

import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OnlineUserManager {
    private Map<String, ClientConnection> onlineUsers;
    private static OnlineUserManager onlineUserManager;
    static {
        onlineUserManager = new OnlineUserManager();
    }
    private OnlineUserManager() {
        onlineUsers = new ConcurrentHashMap<>();
    }
    public void insertClient(String phone, ClientConnection clientConnection) {
        onlineUsers.put(phone,clientConnection);
    }
    public ClientConnection getClient(String phone) {
        return onlineUsers.get(phone);
    }
    public void removeClient(String phone) {
        onlineUsers.remove(phone);
    }
    public Collection<ClientConnection> getAll() {
        return onlineUsers.values();
    }
    public int getOnlineUsersCount() {
        return onlineUsers.size();
    }
    static public OnlineUserManager getInstance() {
        return onlineUserManager;
    }
    public Map<String,ClientConnection> getOnlineUsers() {
        return onlineUsers;
    }
}
