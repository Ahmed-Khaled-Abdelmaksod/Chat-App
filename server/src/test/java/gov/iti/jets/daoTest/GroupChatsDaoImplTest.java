package gov.iti.jets.daoTest;

import gov.iti.jets.dao.GroupChatsDao;
import gov.iti.jets.dao.GroupChatsDaoImpl;
import gov.iti.jets.entity.GroupChats;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class GroupChatsDaoImplTest {

    static private GroupChatsDao groupChatsDao;

    @BeforeAll
    static void setUp() {
        groupChatsDao = GroupChatsDaoImpl.getInstance();
    }
    @Test
    @DisplayName("Test retrive query of group chat")
    void testFindById() {
        try {
            Optional<GroupChats> groupChats = groupChatsDao.findById(1L);
            groupChats.ifPresent(System.out::println);
            System.out.println(groupChats.isEmpty());
            assertFalse(groupChats.isEmpty(),"The group chat with id \"1\" not found");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed :(");
            fail();
        }
    }
    @Test
    @DisplayName("Test retrive all group chats")
    void testFindAll() {
        try {
            List<GroupChats> groupChats = groupChatsDao.findAll();
            groupChats.forEach(System.out::println);
            assertFalse(groupChats.isEmpty() , "Can't find any groupChat in the database");
        } catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }
    @Test
    @DisplayName("Test insert a group chat at the db")
    void testSave() {
        try {
            GroupChats groupChats = new GroupChats();
            groupChats.setName("EL mahamez");
            groupChats.setDescription("postan EL mahamez");
            groupChats.setCreatedBy(1L);
            groupChats.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            boolean isInserted = groupChatsDao.save(groupChats);
            assertTrue(isInserted,"Can't insert the group to db");
        } catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }
    @Test
    @DisplayName("Test Update method")
    void testUpdate() {
        try {
            GroupChats groupChats = new GroupChats();
            groupChats.setDescription("testawy");
            groupChats.setName("new name");
            groupChats.setId(2L);
            boolean isUpdated = groupChatsDao.update(groupChats);
            assertTrue(isUpdated,"No rows updated :(");
            assert (groupChats.getName().equals(groupChatsDao.findById(2L).get().getName()));
        } catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }
    @Test
    @DisplayName("Test Delete method")
    void testDelete() {
        try {
            GroupChats groupChats = new GroupChats();
            groupChats.setName("sasa");
            groupChats.setDescription("postan EL mahamez");
            groupChats.setCreatedBy(1L);
            groupChats.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            boolean isInserted = groupChatsDao.save(groupChats);
            assertTrue(isInserted,"Can't insert the row");
            boolean isDeleted = groupChatsDao.delete(groupChats.getId());
            assertTrue(isDeleted,"Can't delete the row passed");
        }catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }
    @Test
    @DisplayName("Test get count method")
    void testGetCount() {
        try {
            assertTrue(groupChatsDao.getCount() > 0);
        }catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }

}
