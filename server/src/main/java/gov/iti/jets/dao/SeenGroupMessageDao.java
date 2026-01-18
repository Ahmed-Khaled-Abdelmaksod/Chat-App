package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupMessage;

import java.sql.SQLException;
import java.util.List;

public interface SeenGroupMessageDao {
    boolean markMessageAsSeen(long messageId, long userId) throws SQLException;

    boolean isSeenByUser(long messageId, long userId) throws SQLException;

    int getSeenCountForMessage(long messageId) throws SQLException;

    List<GroupMessage> getUnseenMessagesForUser(long userId, long groupId) throws SQLException;

    List<Long> getUsersWhoSawMessage(long messageId) throws SQLException;

    int getParticipantCountForGroup(long groupId) throws SQLException;
}
