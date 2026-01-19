package gov.iti.jets.daoTest;

import gov.iti.jets.dao.AdminDaoImpl;
import gov.iti.jets.entity.Admin;
import gov.iti.jets.entity.Gender;
import gov.iti.jets.exception.DatabaseOperationException;
import gov.iti.jets.exception.EntityAlreadyExistsException;
import gov.iti.jets.exception.EntityNotFoundException;
import org.junit.jupiter.api.*;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AdminDaoImplTest {

    private static AdminDaoImpl adminDao;

    @BeforeAll
    static void setUpDatabase() throws SQLException {
        adminDao = AdminDaoImpl.getInstance();
    }

    @BeforeEach
    void cleanDatabase() throws SQLException {
        adminDao.deleteAll();
    }

    @Test
    @DisplayName("Test add admin successfully")
    @Order(1)
    void testAddAdmin_Success() {

        Admin admin = createSampleAdmin("ARA@example.com", "01552372197");

        Admin result = adminDao.add(admin);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("ARA@example.com", result.getEmail());
        assertEquals("Ahmed", result.getFirstName());
        assertEquals("Ramadan", result.getLastName());
    }

    @Test
    @DisplayName("Test add admin with duplicate email throws exception")
    @Order(2)
    void testAddAdmin_DuplicateEmail_ThrowsException() {

        Admin admin1 = createSampleAdmin("duplicate@example.com", "01552372199");
        Admin admin2 = createSampleAdmin("duplicate@example.com", "01552372197");

        // Act
        adminDao.add(admin1);

        assertThrows(EntityAlreadyExistsException.class, () -> adminDao.add(admin2));
    }

    @Test
    @DisplayName("Test add admin with duplicate phone throws exception")
    @Order(2)
    void testAddAdmin_DuplicatePhone_ThrowsException() {

        Admin admin1 = createSampleAdmin("duplicate1@example.com", "01552372197");
        Admin admin2 = createSampleAdmin("duplicate2@example.com", "01552372197");

        adminDao.add(admin1);

        assertThrows(EntityAlreadyExistsException.class, () -> adminDao.add(admin2));
    }

    @Test
    @DisplayName("Test findById returns admin when exists")
    @Order(3)
    void testFindById_AdminExists() {

        Admin admin = createSampleAdmin("find.by.id@example.com", "01552372197");
        Admin savedAdmin = adminDao.add(admin);

        Optional<Admin> result = adminDao.findById(savedAdmin.getId());

        assertTrue(result.isPresent());
        assertEquals(savedAdmin.getId(), result.get().getId());
        assertEquals("find.by.id@example.com", result.get().getEmail());
    }

    @Test
    @DisplayName("Test findById returns empty when admin does not exist")
    @Order(4)
    void testFindById_AdminNotExists() {

        Optional<Admin> result = adminDao.findById(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test findByEmail returns admin when exists")
    @Order(5)
    void testFindByEmail_AdminExists() {

        Admin admin = createSampleAdmin("find.by.email@example.com", "01552372197");
        adminDao.add(admin);

        Optional<Admin> result = adminDao.findByEmail("find.by.email@example.com");

        assertTrue(result.isPresent());
        assertEquals("find.by.email@example.com", result.get().getEmail());
    }

    @Test
    @DisplayName("Test findByEmail returns empty when admin does not exist")
    @Order(6)
    void testFindByEmail_AdminNotExists() {

        Optional<Admin> result = adminDao.findByEmail("nonexistent@example.com");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test findByPhone returns admin when exists")
    @Order(7)
    void testFindByPhone_AdminExists() {

        Admin admin = createSampleAdmin("phone.test@example.com", "01552372197");
        admin.setPhoneNumber("+9876543210");
        adminDao.add(admin);

        Optional<Admin> result = adminDao.findByPhone("+9876543210");

        assertTrue(result.isPresent());
        assertEquals("+9876543210", result.get().getPhoneNumber());
    }

    @Test
    @DisplayName("Test findByPhone returns empty when phone does not exist")
    @Order(8)
    void testFindByPhone_AdminNotExists() {

        Optional<Admin> result = adminDao.findByPhone("+0000000000");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test findAll returns list of admins")
    @Order(9)
    void testFindAll_ReturnsAdminList() {

        adminDao.add(createSampleAdmin("admin1@example.com", "01552372197"));
        adminDao.add(createSampleAdmin("admin2@example.com", "01552372193"));
        adminDao.add(createSampleAdmin("admin3@example.com", "01552372195"));

        List<Admin> result = adminDao.findAll();

        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("Test findAll returns empty list when no admins")
    @Order(10)
    void testFindAll_ReturnsEmptyList() {

        List<Admin> result = adminDao.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test findByRole returns admins with specific role")
    @Order(11)
    void testFindByRole_ReturnsAdminsWithRole() {

        Admin admin1 = createSampleAdmin("super1@example.com","01552372197");
        admin1.setRole("SUPER_ADMIN");
        adminDao.add(admin1);

        Admin admin2 = createSampleAdmin("super2@example.com","01552372195");
        admin2.setRole("SUPER_ADMIN");
        adminDao.add(admin2);

        Admin admin3 = createSampleAdmin("regular@example.com","01552372193");
        admin3.setRole("ADMIN");
        adminDao.add(admin3);

        List<Admin> result = adminDao.findByRole("SUPER_ADMIN");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> "SUPER_ADMIN".equals(a.getRole())));
    }

    @Test
    @DisplayName("Test count returns correct number of admins")
    @Order(12)
    void testCount_ReturnsCorrectCount() {

        adminDao.add(createSampleAdmin("count1@example.com", "01552372197"));
        adminDao.add(createSampleAdmin("count2@example.com", "01552372195"));
        adminDao.add(createSampleAdmin("count3@example.com", "01552372193"));
        adminDao.add(createSampleAdmin("count4@example.com", "01552372191"));
        adminDao.add(createSampleAdmin("count5@example.com", "01552372199"));

        long result = adminDao.count();

        assertEquals(5L, result);
    }

    @Test
    @DisplayName("Test count returns zero when no admins")
    @Order(13)
    void testCount_ReturnsZero() {

        long result = adminDao.count();

        assertEquals(0L, result);
    }

    @Test
    @DisplayName("Test update admin successfully")
    @Order(14)
    void testUpdate_Success() {

        Admin admin = createSampleAdmin("update.test@example.com", "01552372197");
        Admin savedAdmin = adminDao.add(admin);

        savedAdmin.setFirstName("Abo");
        savedAdmin.setLastName("Khalid");
        savedAdmin.setCountry("Canada");

        Admin result = adminDao.update(savedAdmin);

        assertNotNull(result);
        assertEquals("Abo", result.getFirstName());
        assertEquals("Khalid", result.getLastName());
        assertEquals("Canada", result.getCountry());

        Optional<Admin> updated = adminDao.findById(savedAdmin.getId());
        assertTrue(updated.isPresent());
        assertEquals("Abo", updated.get().getFirstName());
    }

    @Test
    @DisplayName("Test update admin with null ID throws exception")
    @Order(15)
    void testUpdate_NullId_ThrowsException() {

        Admin admin = createSampleAdmin("null.id@example.com", "01552372197");
        admin.setId(null);

        assertThrows(IllegalArgumentException.class, () -> adminDao.update(admin));
    }

    @Test
    @DisplayName("Test update non-existent admin throws exception")
    @Order(16)
    void testUpdate_NonExistentAdmin_ThrowsException() {

        Admin admin = createSampleAdmin("nonexistent@example.com", "01552372197");
        admin.setId(999L);

        assertThrows(EntityNotFoundException.class, () -> adminDao.update(admin));
    }

    @Test
    @DisplayName("Test admin with all fields set correctly")
    @Order(17)
    void testAddAdmin_AllFields() {

        Admin admin = new Admin();
        admin.setPhoneNumber("+1234567890");
        admin.setFirstName("Mo");
        admin.setLastName("Salah");
        admin.setEmail("mo.salah@example.com");
        admin.setPasswordHash("hashedpassword123");
        admin.setPicture("mo.jpg");
        admin.setGender(Gender.FEMALE);
        admin.setCountry("UK");
        admin.setDateOfBirth(LocalDate.of(1995, 5, 15));
        admin.setStatus("ACTIVE");
        admin.setRole("MODERATOR");

        Admin result = adminDao.add(admin);

        assertNotNull(result.getId());
        assertEquals("+1234567890", result.getPhoneNumber());
        assertEquals("Mo", result.getFirstName());
        assertEquals("Salah", result.getLastName());
        assertEquals("mo.salah@example.com", result.getEmail());
        assertEquals(Gender.FEMALE, result.getGender());
        assertEquals("UK", result.getCountry());
        assertEquals(LocalDate.of(1995, 5, 15), result.getDateOfBirth());
        assertEquals("ACTIVE", result.getStatus());
        assertEquals("MODERATOR", result.getRole());
    }
    

    private Admin createSampleAdmin(String email, String phone) {
        Admin admin = new Admin();
        admin.setPhoneNumber(phone);
        admin.setFirstName("Ahmed");
        admin.setLastName("Ramadan");
        admin.setEmail(email);
        admin.setPasswordHash("hashedpassword123");
        admin.setPicture("profile.jpg");
        admin.setGender(Gender.MALE);
        admin.setCountry("EGY");
        admin.setDateOfBirth(LocalDate.of(2000, 4, 4));
        admin.setStatus("ACTIVE");
        admin.setRole("SUPER_ADMIN");
        return admin;
    }
}