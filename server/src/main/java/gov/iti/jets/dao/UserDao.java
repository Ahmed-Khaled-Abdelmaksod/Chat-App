package gov.iti.jets.dao;

import gov.iti.jets.entity.User;
import gov.iti.jets.entity.UserStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface UserDao {

    Optional<User> findById(Long id) throws SQLException;

    Optional<User> findByEmail(String email) throws SQLException;
    Optional<User> findByPhoneNumber(String phoneNumber) throws SQLException;
    User save(User user) throws SQLException;

    List<User> findAll() throws SQLException;

    boolean update(User user) throws SQLException;

    boolean updateUserStatus(Long userId, UserStatus newStatus);
}
