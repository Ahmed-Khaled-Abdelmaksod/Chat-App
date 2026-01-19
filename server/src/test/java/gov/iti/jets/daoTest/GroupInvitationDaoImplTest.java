package gov.iti.jets.daoTest;

import gov.iti.jets.dao.GroupInvitationDao;
import gov.iti.jets.dao.GroupInvitationDaoImpl;
import gov.iti.jets.entity.GroupInvitation;
import gov.iti.jets.entity.InvitationStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class GroupInvitationDaoImplTest {

    static private GroupInvitationDao groupInvitationDao;

    @BeforeAll
    static void setUp() {
        groupInvitationDao = GroupInvitationDaoImpl.getInstance();
    }

    @Test
    @DisplayName("Test create a group invitation")
    void testCreate() {
        try {
            GroupInvitation invitation = new GroupInvitation();
            invitation.setInviterId(1L);
            invitation.setInviteeId(2L);
            invitation.setTargetGroupId(1L);
            invitation.setStatus(InvitationStatus.PENDING);
            invitation.setCreatedAt(new Timestamp(System.currentTimeMillis()));

            boolean created = groupInvitationDao.create(invitation);
            assertTrue(created, "Failed to create invitation");
            assertTrue(invitation.getId() > 0, "Invitation ID should be set after creation");
            System.out.println("Created invitation with ID: " + invitation.getId());
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test find invitation by ID")
    void testFindById() {
        try {
            // First create an invitation
            GroupInvitation invitation = new GroupInvitation();
            invitation.setInviterId(1L);
            invitation.setInviteeId(3L);
            invitation.setTargetGroupId(1L);
            invitation.setStatus(InvitationStatus.PENDING);
            invitation.setCreatedAt(new Timestamp(System.currentTimeMillis()));

            boolean created = groupInvitationDao.create(invitation);
            assertTrue(created, "Failed to create test invitation");

            // Now find it
            Optional<GroupInvitation> found = groupInvitationDao.findById(invitation.getId());
            assertTrue(found.isPresent(), "Invitation not found by ID: " + invitation.getId());
            assertEquals(InvitationStatus.PENDING, found.get().getStatus());
            System.out.println("Found invitation: " + found.get());
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test find invitations by invitee ID")
    void testFindByInviteeId() {
        try {
            List<GroupInvitation> invitations = groupInvitationDao.findByInviteeId(2L);
            assertNotNull(invitations, "Invitations list should not be null");
            invitations.forEach(System.out::println);
            System.out.println("Found " + invitations.size() + " invitations for invitee 2");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test find invitations by inviter ID")
    void testFindByInviterId() {
        try {
            List<GroupInvitation> invitations = groupInvitationDao.findByInviterId(1L);
            assertNotNull(invitations, "Invitations list should not be null");
            invitations.forEach(System.out::println);
            System.out.println("Found " + invitations.size() + " invitations sent by inviter 1");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test find invitations by group ID")
    void testFindByGroupId() {
        try {
            List<GroupInvitation> invitations = groupInvitationDao.findByGroupId(1L);
            assertNotNull(invitations, "Invitations list should not be null");
            invitations.forEach(System.out::println);
            System.out.println("Found " + invitations.size() + " invitations for group 1");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test update invitation status")
    void testUpdateStatus() {
        try {
            // Create an invitation
            GroupInvitation invitation = new GroupInvitation();
            invitation.setInviterId(1L);
            invitation.setInviteeId(4L);
            invitation.setTargetGroupId(1L);
            invitation.setStatus(InvitationStatus.PENDING);
            invitation.setCreatedAt(new Timestamp(System.currentTimeMillis()));

            boolean created = groupInvitationDao.create(invitation);
            assertTrue(created, "Failed to create test invitation");

            // Update status to ACCEPTED
            boolean updated = groupInvitationDao.updateStatus(invitation.getId(), InvitationStatus.ACCEPTED);
            assertTrue(updated, "Failed to update invitation status");

            // Verify the update
            Optional<GroupInvitation> found = groupInvitationDao.findById(invitation.getId());
            assertTrue(found.isPresent(), "Invitation not found after update");
            assertEquals(InvitationStatus.ACCEPTED, found.get().getStatus());
            assertNotNull(found.get().getRespondedAt(), "respondedAt should be set after status update");
            System.out.println("Updated invitation: " + found.get());
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test hasPendingInvitation")
    void testHasPendingInvitation() {
        try {
            // Create a pending invitation using existing user IDs (1-4 exist in DB)
            GroupInvitation invitation = new GroupInvitation();
            invitation.setInviterId(1L);
            invitation.setInviteeId(4L); // User 4 exists (Mona)
            invitation.setTargetGroupId(1L);
            invitation.setStatus(InvitationStatus.PENDING);
            invitation.setCreatedAt(new Timestamp(System.currentTimeMillis()));

            groupInvitationDao.create(invitation);

            // Check if pending invitation exists
            boolean hasPending = groupInvitationDao.hasPendingInvitation(4L, 1L);
            assertTrue(hasPending, "Should have pending invitation for user 4 in group 1");

            // Check for non-existent pending invitation
            boolean noPending = groupInvitationDao.hasPendingInvitation(999L, 999L);
            assertFalse(noPending, "Should not have pending invitation for non-existent user/group");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test delete invitation")
    void testDelete() {
        try {
            // Create an invitation using existing user IDs
            GroupInvitation invitation = new GroupInvitation();
            invitation.setInviterId(1L);
            invitation.setInviteeId(3L); // User 3 exists (John)
            invitation.setTargetGroupId(2L); // Group 2 to avoid conflicts
            invitation.setStatus(InvitationStatus.PENDING);
            invitation.setCreatedAt(new Timestamp(System.currentTimeMillis()));

            boolean created = groupInvitationDao.create(invitation);
            assertTrue(created, "Failed to create test invitation");

            Long invitationId = invitation.getId();

            // Delete it
            boolean deleted = groupInvitationDao.delete(invitationId);
            assertTrue(deleted, "Failed to delete invitation");

            // Verify deletion
            Optional<GroupInvitation> found = groupInvitationDao.findById(invitationId);
            assertTrue(found.isEmpty(), "Invitation should be deleted");
            System.out.println("Successfully deleted invitation with ID: " + invitationId);
        } catch (SQLException e) {
            e.printStackTrace();
            fail("SQLException occurred: " + e.getMessage());
        }
    }
}
