package gov.iti.jets.dao;

import gov.iti.jets.entity.User;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.enums.Gender;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Stack;

public interface UserDao {
    User addUser(User user) throws SQLException ;
    Optional<User> findByEmail(String email) throws SQLException;
    Optional<User> findByPhone(String phone) throws SQLException;
    Optional<User> findById(Long id) throws SQLException;
    List<User> findAll() throws SQLException;
    boolean update(User user) throws SQLException;
    void clean();
    boolean updateUserStatus(Long userId, UserStatus newStatus);
    public boolean updatePictureUrl(String url, Long id);
    long getCount() throws SQLException;
    Map<Gender,Long> getGenderCount() throws SQLException;
    Map<String,Long> getCountryCount() throws SQLException;

    public boolean updateName(Long id, String firstName, String lastName);
    public boolean updateBio(Long id, String bio);
}
