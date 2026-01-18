package gov.iti.jets.daoTest;

import gov.iti.jets.dao.GroupParticipantsDao;
import gov.iti.jets.dao.GroupParticipantsDaoImpl;
import gov.iti.jets.entity.GroupParticipant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

public class GroupParticipantsDaoImplTest {
    static private GroupParticipantsDao groupParticipantsDao;

    @BeforeAll
    static void setUp() {
        groupParticipantsDao = GroupParticipantsDaoImpl.getInstance();
    }

    @Test
    @DisplayName("Test getting a participant")
    void testFindById() {
        try {
            Optional<GroupParticipant> groupParticipant = groupParticipantsDao.findById(1L);
            groupParticipant.ifPresent(System.out::println);
            System.out.println(groupParticipant.isEmpty());
            assertFalse(groupParticipant.isEmpty(),"The group chat with id \"1\" not found");
        } catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    @DisplayName("Test findAll api")
    void testFindAll() {
        try{
            List<GroupParticipant> groupParticipants = groupParticipantsDao.findAll();
            groupParticipants.forEach(System.out::println);
            assertFalse(groupParticipants.isEmpty() , "Can't find any groupChat in the database");
        }catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }
}
