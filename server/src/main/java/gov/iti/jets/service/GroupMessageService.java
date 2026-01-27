package gov.iti.jets.service;

import gov.iti.jets.dao.GroupChatsDao;
import gov.iti.jets.dao.GroupChatsDaoImpl;
import gov.iti.jets.dao.GroupMessageDao;
import gov.iti.jets.dao.GroupMessageDaoImpl;
import gov.iti.jets.dao.SeenGroupMessageDao;
import gov.iti.jets.dao.SeenGroupMessageDaoImpl;
import gov.iti.jets.entity.GroupMessage;
import gov.iti.jets.exceptions.GroupNotFoundException;
import gov.iti.jets.exceptions.GroupMessageNotFoundException;
import gov.iti.jets.exceptions.GroupMessageSendException;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupMessageService {

    private static final GroupMessageService instance;
    private final GroupMessageDao groupMessageDao;
    private final SeenGroupMessageDao seenGroupMessageDao;
    private final GroupChatsDao groupChatsDao;

    static {
        instance = new GroupMessageService(
                GroupMessageDaoImpl.getInstance(),
                SeenGroupMessageDaoImpl.getInstance(),
                GroupChatsDaoImpl.getInstance());
    }

    private GroupMessageService(GroupMessageDao groupMessageDao,
                                SeenGroupMessageDao seenGroupMessageDao,
                                GroupChatsDao groupChatsDao) {
        this.groupMessageDao = groupMessageDao;
        this.seenGroupMessageDao = seenGroupMessageDao;
        this.groupChatsDao = groupChatsDao;
    }

    public static GroupMessageService getInstance() {
        return instance;
    }

    /**
     * Sends a message to a group.
     *
     * @param message the message to send
     * @return the ID of the created message
     * @throws GroupNotFoundException    if the group does not exist
     * @throws GroupMessageSendException if the message could not be sent
     */
    public long sendMessage(GroupMessage message) {
        try {
            // Validate group exists
            if (groupChatsDao.findById((long) message.getGroupId()).isEmpty()) {
                throw new GroupNotFoundException("Group with ID " + message.getGroupId() + " not found");
            }

            long messageId = groupMessageDao.create(message);
            if (messageId == -1) {
                throw new GroupMessageSendException("Failed to create message");
            }
            return messageId;
        } catch (SQLException e) {
            throw new GroupMessageSendException("Database error while sending message", e);
        }
    }

    /**
     * Gets all messages for a group.
     *
     * @param groupId the group ID
     * @return list of messages
     * @throws GroupNotFoundException if the group does not exist
     */
    public List<GroupMessage> getMessagesByGroup(long groupId) {
        try {
            if (groupChatsDao.findById(groupId).isEmpty()) {
                throw new GroupNotFoundException("Group with ID " + groupId + " not found");
            }
            return groupMessageDao.findByGroupId(groupId);
        } catch (SQLException e) {
            throw new GroupMessageSendException("Database error while fetching messages", e);
        }
    }

    /**
     * Gets a specific message by ID.
     *
     * @param messageId the message ID
     * @return the message
     * @throws GroupMessageNotFoundException if the message does not exist
     */
    public GroupMessage getMessageById(long messageId) {
        try {
            Optional<GroupMessage> message = groupMessageDao.findById(messageId);
            if (message.isEmpty()) {
                throw new GroupMessageNotFoundException("Message with ID " + messageId + " not found");
            }
            return message.get();
        } catch (SQLException e) {
            throw new GroupMessageSendException("Database error while fetching message", e);
        }
    }

    /**
     * Marks a message as seen by a user.
     *
     * @param userId    the user ID
     * @param messageId the message ID
     * @return true if marked as seen
     * @throws GroupMessageNotFoundException if the message does not exist
     */
    public boolean markMessageAsSeen(long userId, long messageId) {
        try {
            if (groupMessageDao.findById(messageId).isEmpty()) {
                throw new GroupMessageNotFoundException("Message with ID " + messageId + " not found");
            }
            if (seenGroupMessageDao.isSeenByUser(messageId, userId)) {
                return true; // Already seen
            }
            return seenGroupMessageDao.markMessageAsSeen(messageId, userId);
        } catch (SQLException e) {
            throw new GroupMessageSendException("Database error while marking message as seen", e);
        }
    }

    /**
     * Gets the count of users who have seen a message.
     *
     * @param messageId the message ID
     * @return the count
     */
    public int getSeenCount(long messageId) {
        try {
            return seenGroupMessageDao.getSeenCountForMessage(messageId);
        } catch (SQLException e) {
            throw new GroupMessageSendException("Database error while fetching seen count", e);
        }
    }

    /**
     * Gets unseen messages for a user in a group.
     *
     * @param userId  the user ID
     * @param groupId the group ID
     * @return list of unseen messages
     * @throws GroupNotFoundException if the group does not exist
     */
    public List<GroupMessage> getUnseenMessages(long userId, long groupId) {
        try {
            if (groupChatsDao.findById(groupId).isEmpty()) {
                throw new GroupNotFoundException("Group with ID " + groupId + " not found");
            }
            List<Long> messageIds = seenGroupMessageDao.getUnseenMessageIdsForUser(userId, groupId);
            List<GroupMessage> messages = new ArrayList<>();
            for (Long id : messageIds) {
                groupMessageDao.findById(id).ifPresent(messages::add);
            }
            return messages;
        } catch (SQLException e) {
            throw new GroupMessageSendException("Database error while fetching unseen messages", e);
        }
    }

    /**
     * Gets the list of user IDs who have seen a message.
     *
     * @param messageId the message ID
     * @return list of user IDs
     * @throws GroupMessageNotFoundException if the message does not exist
     */
    public List<Long> getUsersWhoSawMessage(long messageId) {
        try {
            if (groupMessageDao.findById(messageId).isEmpty()) {
                throw new GroupMessageNotFoundException("Message with ID " + messageId + " not found");
            }
            return seenGroupMessageDao.getUsersWhoSawMessage(messageId);
        } catch (SQLException e) {
            throw new GroupMessageSendException("Database error while fetching users who saw message", e);
        }
    }

    /**
     * Checks if a message has been seen by all participants in the group.
     *
     * @param messageId the message ID
     * @return true if all participants have seen the message
     * @throws GroupMessageNotFoundException if the message does not exist
     */
    public boolean isSeenByAll(long messageId) {
        try {
            Optional<GroupMessage> messageOpt = groupMessageDao.findById(messageId);
            if (messageOpt.isEmpty()) {
                throw new GroupMessageNotFoundException("Message with ID " + messageId + " not found");
            }

            long groupId = messageOpt.get().getGroupId();
            int participantCount = seenGroupMessageDao.getParticipantCountForGroup(groupId);
            int seenCount = seenGroupMessageDao.getSeenCountForMessage(messageId);

            return seenCount >= participantCount;
        } catch (SQLException e) {
            throw new GroupMessageSendException("Database error while checking if seen by all", e);
        }
    }
}
