package gov.iti.jets.daoTest;

import gov.iti.jets.dao.GroupMessageDao;
import gov.iti.jets.dao.GroupMessageDaoImpl;
import gov.iti.jets.entity.GroupMessage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class GroupMessageDaoImplTest {

    static private GroupMessageDao groupMessageDao;

    @BeforeAll
    static void setUp() {
        groupMessageDao = GroupMessageDaoImpl.getInstance();
    }

    @Test
    @DisplayName("Test create a group message")
    void testCreate() {
        try {
            GroupMessage message = new GroupMessage();
            message.setGroupId(1L);
            message.setSenderId(1L);
            message.setContent("Test message from JUnit");
            message.setSentAt(new Timestamp(System.currentTimeMillis()));

            long messageId = groupMessageDao.create(message);
            assertTrue(messageId > 0, "Failed to create message, returned ID: " + messageId);
            System.out.println("Created message with ID: " + messageId);
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test find message by ID")
    void testFindById() {
        try {
            // First create a message
            GroupMessage message = new GroupMessage();
            message.setGroupId(1L);
            message.setSenderId(1L);
            message.setContent("Test findById message");
            message.setSentAt(new Timestamp(System.currentTimeMillis()));

            long messageId = groupMessageDao.create(message);
            assertTrue(messageId > 0, "Failed to create test message");

            // Now find it
            Optional<GroupMessage> found = groupMessageDao.findById(messageId);
            assertTrue(found.isPresent(), "Message not found by ID: " + messageId);
            assertEquals("Test findById message", found.get().getContent());
            System.out.println("Found message: " + found.get());
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test find messages by group ID")
    void testFindByGroupId() {
        try {
            List<GroupMessage> messages = groupMessageDao.findByGroupId(1L);
            assertNotNull(messages, "Messages list should not be null");
            messages.forEach(System.out::println);
            System.out.println("Found " + messages.size() + " messages for group 1");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test find non-existent message returns empty Optional")
    void testFindByIdNotFound() {
        try {
            Optional<GroupMessage> found = groupMessageDao.findById(-1L);
            assertTrue(found.isEmpty(), "Should return empty Optional for non-existent ID");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }
}
