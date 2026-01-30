package gov.iti.jets.rmiservices;

import gov.iti.jets.dao.AdminDao;
import gov.iti.jets.dao.AdminDaoImpl;
import gov.iti.jets.dto.AdminDto;
import gov.iti.jets.dto.AdminLoginResultDto;
import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.entity.Admin;
import gov.iti.jets.enums.AdminRegisterationStatus;
import gov.iti.jets.enums.AdminStatus;
import gov.iti.jets.enums.LoginStatus;
import gov.iti.jets.exceptions.AdminNotFoundException;
import gov.iti.jets.exceptions.EntityAlreadyExistsException;
import gov.iti.jets.interfaces.admin.AdminAuthServiceInt;
import gov.iti.jets.mapper.AdminMapper;
import gov.iti.jets.util.PasswordUtil;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.Optional;

public class AdminAuthServiceImpl extends UnicastRemoteObject implements AdminAuthServiceInt {
    public AdminAuthServiceImpl() throws RemoteException {
        super();
    }


    @Override
    public AdminLoginResultDto login(LoginDto adminInfo) throws RemoteException {
        AdminDao adminDao = AdminDaoImpl.getInstance();
        Optional<Admin> admin = adminDao.findByPhone(adminInfo.getPhoneNumber());
        AdminLoginResultDto adminLoginResultDto = new AdminLoginResultDto();
        if(admin.isPresent()) {
            if(PasswordUtil.verifyPassword(adminInfo.getPassword(),admin.get().getPasswordHash())){
                adminLoginResultDto.setLoginStatus(LoginStatus.ACCESSGRANT);
                adminLoginResultDto.setAdminDto(AdminMapper.toAdminDto(admin.get()));
                if(AdminStatus.valueOf(admin.get().getStatus()) == AdminStatus.PENDING) {
                    adminLoginResultDto.setFirstLogin(true);
                }
            }
            else {
                adminLoginResultDto.setLoginStatus(LoginStatus.FAILEDLOGIN);
            }
        }else {
            adminLoginResultDto.setLoginStatus(LoginStatus.USERNOTFOUND);
        }
        return adminLoginResultDto;
    }

    @Override
    public AdminRegisterationStatus register(AdminDto adminDto) throws RemoteException {
        AdminDao adminDao = AdminDaoImpl.getInstance();

        try {
            Admin admin = AdminMapper.toEntity(adminDto);

            admin.setPasswordHash(PasswordUtil.hashPassword("Admin123"));
            admin.setStatus(AdminStatus.PENDING.toString());

            adminDao.add(admin);

            return AdminRegisterationStatus.ADMINADDED;

        } catch (EntityAlreadyExistsException e) {

            if (e.getMessage().contains("email")) {
                return AdminRegisterationStatus.ADMINEMAILFOUNDED;
            } else if (e.getMessage().contains("phone")) {
                return AdminRegisterationStatus.ADMINPHONEFOUNDED;
            }
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Server Error: " + e.getMessage());
        }
    }

    @Override
    public boolean updatePassword(AdminDto adminDto, String plainPassword) throws RemoteException {
        AdminDao adminDao = AdminDaoImpl.getInstance();
        String hashed = PasswordUtil.hashPassword(plainPassword);
        return adminDao.updateSecurityDetails(
                adminDto.getAdminId(),
                hashed,
                AdminStatus.ACTIVE.toString()
        );
    }
}
