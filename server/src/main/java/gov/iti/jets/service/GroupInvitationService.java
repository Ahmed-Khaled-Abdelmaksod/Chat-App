package gov.iti.jets.service;

import gov.iti.jets.dao.*;
import gov.iti.jets.entity.GroupInvitation;
import gov.iti.jets.entity.GroupParticipant;
import gov.iti.jets.entity.GroupParticipantRole;
import gov.iti.jets.entity.InvitationStatus;
import gov.iti.jets.exceptions.GroupInvitationNotFoundException;
import gov.iti.jets.exceptions.GroupNotFoundException;
import gov.iti.jets.exceptions.UserNotFoundException;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class GroupInvitationService {

    private static final GroupInvitationService instance;
    private final GroupInvitationDao groupInvitationDao;
    private final GroupChatsDao groupChatsDao;
    private final UserDao userDao;
    private final GroupParticipantsDao groupParticipantsDao;

    static {
        instance = new GroupInvitationService(
                GroupInvitationDaoImpl.getInstance(),
                GroupChatsDaoImpl.getInstance(),
                UserDaoImpl.getInstance(),
                GroupParticipantsDaoImpl.getInstance());
    }

    private GroupInvitationService(GroupInvitationDao groupInvitationDao,
            GroupChatsDao groupChatsDao,
            UserDao userDao,
            GroupParticipantsDao groupParticipantsDao) {
        this.groupInvitationDao = groupInvitationDao;
        this.groupChatsDao = groupChatsDao;
        this.userDao = userDao;
        this.groupParticipantsDao = groupParticipantsDao;
    }

    public static GroupInvitationService getInstance() {
        return instance;
    }

    public void createInvitation(Long inviterId, Long inviteeId, Long groupId) {
        try {
            // Validate users exist
            if (userDao.findById(inviterId.longValue()).isEmpty()) {
                throw new UserNotFoundException("Inviter with ID " + inviterId + " not found");
            }
            if (userDao.findById(inviteeId.longValue()).isEmpty()) {
                throw new UserNotFoundException("Invitee with ID " + inviteeId + " not found");
            }

            // Validate group exists
            if (groupChatsDao.findById(groupId).isEmpty()) {
                throw new GroupNotFoundException("Group with ID " + groupId + " not found");
            }

            // Validate inviter is a participant of the group
            if (!groupParticipantsDao.isUserParticipant(groupId, inviterId)) {
                throw new IllegalStateException("Inviter is not a participant of the group");
            }

            // Validate invitee is NOT already a participant
            if (groupParticipantsDao.isUserParticipant(groupId, inviteeId)) {
                throw new IllegalStateException("User is already a participant of the group");
            }

            // Validate no pending invitation already exists
            if (groupInvitationDao.hasPendingInvitation(inviteeId, groupId)) {
                throw new IllegalStateException("A pending invitation already exists for this user and group");
            }

            GroupInvitation invitation = new GroupInvitation();
            invitation.setInviterId(inviterId);
            invitation.setInviteeId(inviteeId);
            invitation.setTargetGroupId(groupId);
            invitation.setStatus(InvitationStatus.PENDING);

            groupInvitationDao.create(invitation);

        } catch (SQLException e) {
            throw new RuntimeException("Database error while creating invitation", e);
        }
    }

    public void acceptInvitation(Long invitationId) {
        try {
            Optional<GroupInvitation> invitationOpt = groupInvitationDao.findById(invitationId);
            if (invitationOpt.isEmpty()) {
                throw new GroupInvitationNotFoundException("Invitation with ID " + invitationId + " not found");
            }
            GroupInvitation invitation = invitationOpt.get();

            if (invitation.getStatus() != InvitationStatus.PENDING) {
                throw new IllegalStateException("Invitation is not in PENDING state");
            }

            // Update status
            groupInvitationDao.updateStatus(invitationId, InvitationStatus.ACCEPTED);

            // Add to group participants
            GroupParticipant participant = new GroupParticipant();
            participant.setGroupId(invitation.getTargetGroupId());
            participant.setUserId(invitation.getInviteeId());
            participant.setRole(GroupParticipantRole.MEMBER);
            participant.setJoinedAt(new Timestamp(System.currentTimeMillis()));

            groupParticipantsDao.save(participant);

        } catch (SQLException e) {
            throw new RuntimeException("Database error while accepting invitation", e);
        }
    }

    public void rejectInvitation(Long invitationId) {
        updateInvitationStatus(invitationId, InvitationStatus.REJECTED);
    }

    public void cancelInvitation(Long invitationId) {
        updateInvitationStatus(invitationId, InvitationStatus.CANCELLED);
    }

    private void updateInvitationStatus(Long invitationId, InvitationStatus status) {
        try {
            Optional<GroupInvitation> invitationOpt = groupInvitationDao.findById(invitationId);
            if (invitationOpt.isEmpty()) {
                throw new GroupInvitationNotFoundException("Invitation with ID " + invitationId + " not found");
            }

            if (invitationOpt.get().getStatus() != InvitationStatus.PENDING) {
                throw new IllegalStateException("Invitation is not in PENDING state");
            }

            groupInvitationDao.updateStatus(invitationId, status);
        } catch (SQLException e) {
            throw new RuntimeException("Database error while updating invitation status", e);
        }
    }

    public List<GroupInvitation> getPendingInvitationsForUser(Long userId) {
        try {
            List<GroupInvitation> invitations = groupInvitationDao.findByInviteeId(userId);
            return invitations.stream()
                    .filter(inv -> inv.getStatus() == InvitationStatus.PENDING)
                    .toList();
        } catch (SQLException e) {
            throw new RuntimeException("Database error while fetching invitations", e);
        }
    }

    public GroupInvitation getInvitationById(Long invitationId) {
        try {
            return groupInvitationDao.findById(invitationId)
                    .orElseThrow(() -> new GroupInvitationNotFoundException(
                            "Invitation with ID " + invitationId + " not found"));
        } catch (SQLException e) {
            throw new RuntimeException("Database error while fetching invitation", e);
        }
    }

    public List<GroupInvitation> getSentInvitations(Long inviterId) {
        try {
            return groupInvitationDao.findByInviterId(inviterId);
        } catch (SQLException e) {
            throw new RuntimeException("Database error while fetching sent invitations", e);
        }
    }

    public List<GroupInvitation> getInvitationsForGroup(Long groupId) {
        try {
            return groupInvitationDao.findByGroupId(groupId);
        } catch (SQLException e) {
            throw new RuntimeException("Database error while fetching group invitations", e);
        }
    }
}
