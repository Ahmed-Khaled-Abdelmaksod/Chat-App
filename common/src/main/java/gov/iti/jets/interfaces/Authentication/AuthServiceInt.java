package gov.iti.jets.interfaces.Authentication;

import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.dto.RegisterDto;
import gov.iti.jets.dto.UserDto;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AuthServiceInt extends Remote {
    public UserDto Register(RegisterDto registerDto) throws RemoteException;
    public UserDto Login(LoginDto loginDto) throws RemoteException;
    public void ping() throws RemoteException;
}
