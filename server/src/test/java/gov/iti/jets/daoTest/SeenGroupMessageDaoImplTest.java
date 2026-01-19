package gov.iti.jets.daoTest;

import gov.iti.jets.dao.SeenGroupMessageDao;
import gov.iti.jets.dao.SeenGroupMessageDaoImpl;
import gov.iti.jets.dao.GroupMessageDao;
import gov.iti.jets.dao.GroupMessageDaoImpl;
import gov.iti.jets.entity.GroupMessage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SeenGroupMessageDaoImplTest {

    static private SeenGroupMessageDao seenGroupMessageDao;
    static private GroupMessageDao groupMessageDao;

    @BeforeAll
    static void setUp() {
        seenGroupMessageDao = SeenGroupMessageDaoImpl.getInstance();
        groupMessageDao = GroupMessageDaoImpl.getInstance();
    }

    @Test
    @DisplayName("Test mark message as seen")
    void testMarkMessageAsSeen() {
        try {
            // First create a message to mark as seen
            GroupMessage message = new GroupMessage();
            message.setGroupId(1L);
            message.setSenderId(1L);
            message.setContent("Test seen message");
            message.setSentAt(new Timestamp(System.currentTimeMillis()));

            long messageId = groupMessageDao.create(message);
            assertTrue(messageId > 0, "Failed to create test message");

            // Mark it as seen by user 2
            boolean marked = seenGroupMessageDao.markMessageAsSeen(messageId, 2L);
            assertTrue(marked, "Failed to mark message as seen");
            System.out.println("Marked message " + messageId + " as seen by user 2");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test isSeenByUser")
    void testIsSeenByUser() {
        try {
            // Create a message
            GroupMessage message = new GroupMessage();
            message.setGroupId(1L);
            message.setSenderId(1L);
            message.setContent("Test isSeenByUser message");
            message.setSentAt(new Timestamp(System.currentTimeMillis()));

            long messageId = groupMessageDao.create(message);
            assertTrue(messageId > 0, "Failed to create test message");

            // Initially not seen
            boolean seenBefore = seenGroupMessageDao.isSeenByUser(messageId, 3L);
            assertFalse(seenBefore, "Message should not be seen initially");

            // Mark as seen
            seenGroupMessageDao.markMessageAsSeen(messageId, 3L);

            // Now should be seen
            boolean seenAfter = seenGroupMessageDao.isSeenByUser(messageId, 3L);
            assertTrue(seenAfter, "Message should be marked as seen");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test getSeenCountForMessage")
    void testGetSeenCountForMessage() {
        try {
            // Create a message
            GroupMessage message = new GroupMessage();
            message.setGroupId(1L);
            message.setSenderId(1L);
            message.setContent("Test seen count message");
            message.setSentAt(new Timestamp(System.currentTimeMillis()));

            long messageId = groupMessageDao.create(message);

            // Mark as seen by multiple users
            seenGroupMessageDao.markMessageAsSeen(messageId, 1L);
            seenGroupMessageDao.markMessageAsSeen(messageId, 2L);

            int count = seenGroupMessageDao.getSeenCountForMessage(messageId);
            assertTrue(count >= 2, "Seen count should be at least 2, got: " + count);
            System.out.println("Seen count for message " + messageId + ": " + count);
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test getUnseenMessageIdsForUser")
    void testGetUnseenMessageIdsForUser() {
        try {
            List<Long> unseenIds = seenGroupMessageDao.getUnseenMessageIdsForUser(1L, 1L);
            assertNotNull(unseenIds, "Unseen IDs list should not be null");
            System.out.println("Unseen message IDs for user 1 in group 1: " + unseenIds);
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test getUsersWhoSawMessage")
    void testGetUsersWhoSawMessage() {
        try {
            // Create a message
            GroupMessage message = new GroupMessage();
            message.setGroupId(1L);
            message.setSenderId(1L);
            message.setContent("Test users who saw message");
            message.setSentAt(new Timestamp(System.currentTimeMillis()));

            long messageId = groupMessageDao.create(message);

            // Mark as seen by users
            seenGroupMessageDao.markMessageAsSeen(messageId, 1L);
            seenGroupMessageDao.markMessageAsSeen(messageId, 2L);

            List<Long> userIds = seenGroupMessageDao.getUsersWhoSawMessage(messageId);
            assertNotNull(userIds, "User IDs list should not be null");
            assertTrue(userIds.contains(1L), "User 1 should be in the list");
            assertTrue(userIds.contains(2L), "User 2 should be in the list");
            System.out.println("Users who saw message " + messageId + ": " + userIds);
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test getParticipantCountForGroup")
    void testGetParticipantCountForGroup() {
        try {
            int count = seenGroupMessageDao.getParticipantCountForGroup(1L);
            assertTrue(count >= 0, "Participant count should be >= 0");
            System.out.println("Participant count for group 1: " + count);
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }
}
