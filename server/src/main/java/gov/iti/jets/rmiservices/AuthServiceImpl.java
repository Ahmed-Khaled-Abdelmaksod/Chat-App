package gov.iti.jets.rmiservices;

import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.dto.RegisterDto;
import gov.iti.jets.dto.UserDto;
import gov.iti.jets.entity.User;
import gov.iti.jets.exceptions.ValidationException;
import gov.iti.jets.interfaces.Authentication.AuthServiceInt;
import gov.iti.jets.commonutil.FileUtil;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AuthServiceImpl extends UnicastRemoteObject implements AuthServiceInt {

    public AuthServiceImpl() throws RemoteException {
    }

    @Override
    public UserDto Register(RegisterDto registerDto) throws RemoteException, ValidationException {
        var auth = gov.iti.jets.service.AuthService.getInstance();
        return MapUserToDto(auth.register(registerDto));
    }

    @Override
    public UserDto Login(LoginDto loginDto) throws RemoteException {
        var auth = gov.iti.jets.service.AuthService.getInstance();
        return MapUserToDto(auth.login(loginDto));
    }

    @Override
    public void ping() throws RemoteException {

    }

    private UserDto MapUserToDto(User user)
    {
        byte [] image = null;
        if(user.getPictureUrl() != null) {
            try{
                image = FileUtil.loadProfilePicture(user.getPictureUrl()) ;
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        return new UserDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getEmail(),
                image,
                user.getGender().toString(),
                user.getDateOfBirth(),
                user.getCountry(),
                user.getBio(),
                user.getStatus()
        );
    }
}
