package gov.iti.jets.daoTest;

import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import gov.iti.jets.entity.Gender;
import gov.iti.jets.entity.User;
import gov.iti.jets.entity.UserStatus;
import gov.iti.jets.exceptions.EntityAlreadyExistsException;
import org.junit.jupiter.api.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserDaoImplTest {

    private UserDao userDao;

    @BeforeEach
    void setup() {
        userDao = UserDaoImpl.getInstance();
        userDao.clean();
    }

    // ----------------- Helpers -----------------

    private User createUser(String email, String phone) {
        User u = new User();
        u.setFirstName("Ahmed");
        u.setLastName("Ramadan");
        u.setEmail(email);
        u.setPhoneNumber(phone);
        u.setPassword("123456");
        u.setGender(Gender.MALE);
        u.setCountry("Egypt");
        u.setDateOfBirth(LocalDate.of(2000, 1, 1));
        u.setStatus(UserStatus.OFFLINE);
        return u;
    }

    // ----------------- Tests -----------------

    @Test
    @Order(1)
    void addUser_success() throws Exception {

        User user = createUser("a@test.com", "0100000001");
        User saved = userDao.addUser(user);

        assertNotNull(saved.getId());
        assertTrue(saved.getId() > 0);
        assertEquals(saved.getEmail(), user.getEmail());
        assertEquals(saved.getPhoneNumber(), user.getPhoneNumber());
    }

    @Test
    @Order(2)
    void addUser_duplicateEmail_shouldFail() throws Exception {

        userDao.addUser(createUser("dup@test.com", "0100000001"));

        assertThrows(EntityAlreadyExistsException.class, () -> {
            userDao.addUser(createUser("dup@test.com", "0100000002"));
        });
    }

    @Test
    @Order(3)
    void addUser_duplicatePhone_shouldFail() throws Exception {

        userDao.addUser(createUser("p1@test.com", "0100000001"));

        assertThrows(EntityAlreadyExistsException.class, () -> {
            userDao.addUser(createUser("p2@test.com", "0100000001"));
        });
    }

    @Test
    @Order(4)
    void findByEmail_success() throws Exception {

        User user = createUser("find@test.com", "0100000003");
        userDao.addUser(user);

        Optional<User> result = userDao.findByEmail("find@test.com");

        assertTrue(result.isPresent());
        assertEquals("find@test.com", result.get().getEmail());
    }

    @Test
    @Order(5)
    void findById_success() throws Exception {

        User saved = userDao.addUser(createUser("id@test.com", "0100000004"));

        Optional<User> result = userDao.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals(saved.getId(), result.get().getId());
    }

    @Test
    @Order(6)
    void findAll_success() throws Exception {

        userDao.addUser(createUser("u1@test.com", "0101"));
        userDao.addUser(createUser("u2@test.com", "0102"));

        List<User> users = userDao.findAll();

        assertEquals(2, users.size());
    }

    @Test
    @Order(7)
    void update_success() throws Exception {

        User user = userDao.addUser(createUser("up@test.com", "0103"));

        user.setFirstName("Updated");
        boolean updated = userDao.update(user);

        assertTrue(updated);

        User refreshed = userDao.findById(user.getId()).get();
        assertEquals("Updated", refreshed.getFirstName());
    }

    @Test
    @Order(8)
    void findByEmail_notFound() throws SQLException {
        Optional<User> result = userDao.findByEmail("missing@test.com");
        assertTrue(result.isEmpty());
    }
}
