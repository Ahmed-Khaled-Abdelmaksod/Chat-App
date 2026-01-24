package gov.iti.jets.service;

import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import gov.iti.jets.entity.User;
import gov.iti.jets.exception.UserNotFoundException;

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

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User findUserById(Long id) {
        try {
            Optional<User> userOptional = userDao.findById(id);
            if (userOptional.isPresent()) {
                return userOptional.get();
            } else {
                throw new UserNotFoundException("User with id = " + id + " is not found");
            }
        } catch (SQLException e) {
            // Handle
        }
        return null;
    }
    public User findUserByPhoneNumber(String phoneNumber) {
        try {
            Optional<User> userOptional = userDao.findByPhoneNumber(phoneNumber);
            if (userOptional.isPresent()) {
                return userOptional.get();
            } else {
                throw new UserNotFoundException("User with PhoneNumber = " + phoneNumber + " is not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Handle
        }
        return null;
    }

    public User findUserByEmail(String email) {
        try {
            Optional<User> userOptional = userDao.findByEmail(email);
            if (userOptional.isPresent()) {
                return userOptional.get();
            } else {
                throw new UserNotFoundException("User with email = " + email + " is not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Handle
        }
        return null;
    }
    public User Save(User user) {
        User savedUser;
        try {
           savedUser = userDao.save(user);
            if (savedUser == null) {
                throw new RuntimeException("Database error while saving user");
            }
            return savedUser;
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return null;
    }

    public List<User> findAllUsers() {
        try {
            return userDao.findAll();
        } catch (SQLException e) {
            // Handle
        }
        return null;
    }
}
