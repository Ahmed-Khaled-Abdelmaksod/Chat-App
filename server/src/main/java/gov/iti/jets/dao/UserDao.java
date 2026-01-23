package gov.iti.jets.dao;

import gov.iti.jets.entity.User;
import gov.iti.jets.entity.UserStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface UserDao {

    Optional<User> findById(int id) throws SQLException;

    List<User> findAll() throws SQLException;

    boolean update(User user) throws SQLException;

    boolean updateUserStatus(int userId, UserStatus newStatus);
    long getCount()throws SQLException
            ;
}
