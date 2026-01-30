package gov.iti.jets.interfaces.admin;

import gov.iti.jets.dto.AdminDto;
import gov.iti.jets.dto.AdminLoginResultDto;
import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.enums.AdminRegisterationStatus;
import gov.iti.jets.exceptions.AdminNotFoundException;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Optional;

public interface AdminAuthServiceInt extends Remote {
    AdminLoginResultDto login(LoginDto adminInfo) throws RemoteException;
    AdminRegisterationStatus register(AdminDto adminDto) throws RemoteException;
    boolean updatePassword(AdminDto adminDto,String plainPassword) throws RemoteException;
}
