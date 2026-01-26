package gov.iti.jets.dao;

import gov.iti.jets.entity.User;
import gov.iti.jets.entity.UserStatus;
import gov.iti.jets.enums.Gender;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface UserDao {
    User addUser(User user) throws SQLException ;
    Optional<User> findByEmail(String email) throws SQLException;
    Optional<User> findByPhone(String phone) throws SQLException;

    Optional<User> findById(Long id) throws SQLException;

    List<User> findAll() throws SQLException;

    boolean update(User user) throws SQLException;

    boolean updateUserStatus(int userId, UserStatus newStatus);

    void clean();
    boolean updateUserStatus(Long userId, UserStatus newStatus);
    long getCount()throws SQLException;
    Map<Gender,Long> getGenderCount() throws SQLException;
    Map<String,Long> getCountryCount() throws SQLException;
}
