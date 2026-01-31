package gov.iti.jets.interfaces.User;

import gov.iti.jets.dto.UserDto;
import gov.iti.jets.enums.UserStatus;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface UserServiceInt extends Remote {
    public UserDto findUserById(Long id) throws RemoteException;;
    public UserDto findUserByEmail(String email) throws RemoteException;;
    public UserDto findUserByPhone(String phone) throws RemoteException;;
    public boolean updateUserStatus(Long userId, UserStatus newStatus) throws RemoteException; ;
    public boolean updatePicture(byte[] picture, Long id) throws RemoteException;;
    public boolean updateName(String name, Long id) throws RemoteException;;
    public boolean updateBio(Long id, String bio) throws RemoteException;
    void ping() throws RemoteException;
}
