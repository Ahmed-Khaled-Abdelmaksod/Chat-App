package gov.iti.jets.interfaces.Authentication;

import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.dto.RegisterDto;
import gov.iti.jets.entity.User;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AuthServiceInt extends Remote {
    public User Register(RegisterDto registerDto) throws RemoteException;
    public User Login(LoginDto loginDto) throws RemoteException;
}
