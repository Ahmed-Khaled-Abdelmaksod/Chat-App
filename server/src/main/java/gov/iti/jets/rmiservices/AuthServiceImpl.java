package gov.iti.jets.rmiservices;

import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.dto.RegisterDto;
import gov.iti.jets.entity.User;
import gov.iti.jets.exceptions.ValidationException;
import gov.iti.jets.interfaces.Authentication.AuthServiceInt;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AuthServiceImpl extends UnicastRemoteObject implements AuthServiceInt {

    public AuthServiceImpl() throws RemoteException {
    }

    @Override
    public User Register(RegisterDto registerDto) throws RemoteException, ValidationException {
        var auth = gov.iti.jets.service.AuthService.getInstance();
        return auth.register(registerDto);
    }

    @Override
    public User Login(LoginDto loginDto) throws RemoteException {
        var auth = gov.iti.jets.service.AuthService.getInstance();
        return auth.login(loginDto);
    }
}
