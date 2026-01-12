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

    public User findUserById(int id) {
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

    public List<User> findAllUsers() {
        try {
            return userDao.findAll();
        } catch (SQLException e) {
            // Handle
        }
        return null;
    }
}
