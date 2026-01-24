package gov.iti.jets.daoTest;

import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import gov.iti.jets.entity.Gender;
import gov.iti.jets.entity.User;
import gov.iti.jets.entity.UserStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class UserDaoImplTest {
    private static UserDao userDao;

    @BeforeAll
    static void setUp() {
        userDao = UserDaoImpl.getInstance();
    }

    @Test
    @DisplayName("Test retrieve query of User by PhoneNumber")
    void testFindByPhoneNumber() {
        try {
            Optional<User> user = userDao.findByPhoneNumber("01205308666");
            user.ifPresent(System.out::println);
            assertFalse(user.isEmpty(), "user with phone number 01205308666: can't be found");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }

    }
    @Test
    @DisplayName("Test retrieve query of User by Email")
    void testFindByEmail() {
        try {
            Optional<User> user = userDao.findByEmail("sarah@gmail.com");
            user.ifPresent(System.out::println);
            assertFalse(user.isEmpty(), "user with email: can't be found");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }

    }
    @Test
    @DisplayName("Test saving of User")
    void testSaveUser() {
        try {
            LocalDateTime ldt = LocalDateTime.of(2001, 1, 27, 0, 0);
            Timestamp timestamp = Timestamp.valueOf(ldt);
            User user = new User("Sarah","Basily", "01205308666","sarah@gmail.com", "", Gender.FEMALE, timestamp , "Egypt", "Enjoying" , UserStatus.OFFLINE);
            user.setPassword("hash");
            User savedUser = userDao.save(user);
            assertNotNull(savedUser , "User couldn't be saved");
            System.out.println("Saved User: "+ savedUser);
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }

    }
}
