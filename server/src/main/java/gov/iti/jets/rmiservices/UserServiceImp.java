package gov.iti.jets.rmiservices;

import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import gov.iti.jets.dto.UserDto;
import gov.iti.jets.entity.User;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.exceptions.DatabaseOperationException;
import gov.iti.jets.exceptions.UserNotFoundException;
import gov.iti.jets.interfaces.User.UserServiceInt;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.Optional;

public class UserServiceImp
        extends UnicastRemoteObject
            implements UserServiceInt {
    private static final UserServiceImp instance;
    private UserDao userDao = UserDaoImpl.getInstance();

    static {
        try {
            instance = new UserServiceImp();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private UserServiceImp() throws RemoteException {
    }

    public static UserServiceImp getInstance() {
        return instance;
    }

    @Override
    public UserDto findUserById(Long id) throws RemoteException {
        Optional<User> user ;
        try {
            user = userDao.findById(id);
            return MapUserToDto(user.get());
        } catch (Exception e) {
            throw new UserNotFoundException("User with id = " + id + " not found!");
        }
    }

    @Override
    public UserDto findUserByEmail(String email) throws RemoteException {
        Optional<User> user ;
        try {
            user = userDao.findByEmail(email);
            return MapUserToDto(user.get());
        } catch (Exception e) {
            throw new UserNotFoundException("User with id = " + email + " not found!");
        }
    }

    @Override
    public UserDto findUserByPhone(String phone) throws RemoteException {
        Optional<User> user ;
        try {
            user = userDao.findByPhone(phone);
            return MapUserToDto(user.get());
        } catch (Exception e) {
            throw new UserNotFoundException("User with id = " + phone + " not found!");
        }
    }

    @Override
    public boolean updateUserStatus(Long userId, UserStatus newStatus) throws RemoteException {
        return userDao.updateUserStatus(userId, newStatus);
    }

    @Override
    public boolean updatePicture(byte[] picture, Long id) throws RemoteException {
        if(picture != null && picture.length > 0) {
            String url = null;
            try {
                url = FileUtil.saveProfilePicture(picture);
            } catch (IOException e) {
                e.printStackTrace();
            }

            if(url != null) {
                return userDao.updatePictureUrl(url, id);
            }
        }
        return false;
    }

    @Override
    public boolean updateName(String name, Long id) throws RemoteException {
        name = name.trim();
        String firstName = name;
        String lastName = "";
        int idx = name.indexOf(' ');
        if (idx > 0) {
            firstName = name.substring(0, idx).trim();
            lastName = name.substring(idx + 1).trim();
        }

        return userDao.updateName(id, firstName, lastName);
    }

    @Override
    public boolean updateBio(Long id, String bio) throws RemoteException {
        return userDao.updateBio(id, bio);
    }

    @Override
    public void ping() throws RemoteException {

    }

    private UserDto MapUserToDto(User user)
    {
        byte [] image = null;
        if(user.getPictureUrl() != null)
        {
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
