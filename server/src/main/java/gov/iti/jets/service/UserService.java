package gov.iti.jets.service;

import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import gov.iti.jets.entity.User;
import gov.iti.jets.exceptions.DatabaseOperationException;
import gov.iti.jets.exceptions.ValidationException;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserService {

    private static final UserService instance;

    static {
        instance = new UserService(UserDaoImpl.getInstance());
    }

    public static UserService getInstance() {
        return instance;
    }

    private final UserDao userDao;

    public UserService(){
        userDao = UserDaoImpl.getInstance();
    }
    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User addUser(User user) {
        if (user.getEmail() == null) {
            throw new ValidationException("Email is required");
        }

        if (user.getPassword() == null) {
            throw new ValidationException("Password is required");
        }

        if(user.getPhoneNumber() == null) {
            throw new ValidationException("Phone is required");
        }

        if (findUserByPhone(user.getPhoneNumber()) != null) {
            throw new ValidationException("Phone already exists!");
        }

        if (findUserByEmail(user.getEmail()) != null) {
            throw new ValidationException("Email already exists!");
        }

        if(
                user.getGender() == null ||
                        (user.getGender().toString().toUpperCase() != "MALE" &&
                                user.getGender().toString().toUpperCase() != "FEMALE")
        ) {
            throw new ValidationException("Invalid Gender!");
        }

        try{
            return userDao.addUser(user);
        }catch (SQLException e) {
            //throw new DatabaseOperationException(e.getMessage());
            return null;
        }
    }

    public boolean updatePictureUrl(String url, Long id)
    {
        return userDao.updatePictureUrl(url, id);
    }
    public User findUserById(Long id) {
        try {
            Optional<User> userOptional = userDao.findById(id);
            if (userOptional.isPresent()) {
                return userOptional.get();
            } else {
//                throw new UserNotFoundException("User with id = " + id + " is not found");
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException(e.getMessage());
        }
    }

    public User findUserByEmail(String email) {
        try {
            Optional<User> userOptional = userDao.findByEmail(email);
            if (userOptional.isPresent()) {
                return userOptional.get();
            } else {
//                throw new UserNotFoundException("User with email = " + email + " is not found");
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException(e.getMessage());
        }
    }
    public User findUserByPhone(String phone) {
        try {
            Optional<User> userOptional = userDao.findByPhone(phone);
            if (userOptional.isPresent()) {
                return userOptional.get();
            } else {
//                throw new UserNotFoundException("User with phone = " + phone + " is not found");
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException(e.getMessage());
        }
    }
    public List<User> findAllUsers() {
        try {
            return userDao.findAll();
        } catch (SQLException e) {
            throw new DatabaseOperationException(e.getMessage());
        }
    }

    public void cleanDB()
    {
        userDao.clean();
    }
}
