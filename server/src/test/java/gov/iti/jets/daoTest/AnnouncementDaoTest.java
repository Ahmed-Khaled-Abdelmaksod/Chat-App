package gov.iti.jets.daoTest;

import gov.iti.jets.dao.AdminDaoImpl;
import gov.iti.jets.dao.AnnouncementDaoImpl;
import gov.iti.jets.entity.Admin;
import gov.iti.jets.entity.Announcement;
import gov.iti.jets.entity.Gender;
import org.junit.jupiter.api.*;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AnnouncementDaoTest {

    private AnnouncementDaoImpl dao;

    @BeforeAll
    void setupDatabase() throws Exception {
        dao = AnnouncementDaoImpl.getInstance() ;
        AdminDaoImpl.getInstance().deleteAll();
    }

    private Admin getAdmin()
    {
        return AdminDaoImpl.getInstance().add(
                new Admin(
                        1l,
                        "01012345678" + Math.random(),
                        "Ahmed",
                        "Ali",
                        "ahmed@test.com" + Math.random(),
                        "hashed_password_123",
                        null,
                        Gender.MALE,
                        "Egypt",
                        LocalDate.of(1998, 5, 10),
                        "ACTIVE",
                        null,
                        "ADMIN"
                )
        ) ;
    }

    @BeforeEach
    void cleanDatabase() throws SQLException {
        dao.deleteAll();
    }

    // ---------------- CREATE + FIND ----------------

    @Test
    void create_shouldInsertAnnouncement() {
        Announcement a = newAnnouncement();

        Long id = dao.create(a);

        assertNotNull(id);

        Optional<Announcement> saved = dao.findById(id);
        assertTrue(saved.isPresent());
        assertEquals("Test title", saved.get().getTitle());
    }

    // ---------------- FIND ALL ----------------

    @Test
    void findAll_shouldReturnAllAnnouncements() {
        dao.create(newAnnouncement());
        dao.create(newAnnouncement());

        List<Announcement> list = dao.findAll();

        assertEquals(2, list.size());
    }

    // ---------------- FIND BY ADMIN ----------------

    @Test
    void findByAdminId_shouldReturnOnlyMatching() {
        Announcement a1 = newAnnouncement();
        Admin ad1 = getAdmin();
        a1.setAdminId(ad1.getId());

        Announcement a2 = newAnnouncement();
        Admin ad2 = getAdmin();
        a2.setAdminId(ad2.getId());

        dao.create(a1);
        dao.create(a2);

        List<Announcement> list = dao.findByAdminId(ad1.getId());

        assertEquals(1, list.size());
        assertEquals(ad1.getId(), list.get(0).getAdminId());
    }

    // ---------------- UPDATE ----------------

    @Test
    void update_shouldModifyAnnouncement() {
        Announcement a = newAnnouncement();
        Long id = dao.create(a);

        a.setId(id);
        a.setTitle("Updated title");

        boolean updated = dao.update(a);

        assertTrue(updated);

        Announcement saved = dao.findById(id).get();
        assertEquals("Updated title", saved.getTitle());
    }

    // ---------------- DELETE ----------------

    @Test
    void delete_shouldRemoveAnnouncement() {
        Announcement a = newAnnouncement();
        Long id = dao.create(a);

        boolean deleted = dao.delete(id);

        assertTrue(deleted);
        assertTrue(dao.findById(id).isEmpty());
    }

    // ---------------- Helper ----------------

    private Announcement newAnnouncement() {
        Announcement a = new Announcement();

        a.setAdminId(getAdmin().getId());
        a.setTitle("Test title");
        a.setContent("Test content");
        a.setSendAt(LocalDateTime.now());
        return a;
    }
}
