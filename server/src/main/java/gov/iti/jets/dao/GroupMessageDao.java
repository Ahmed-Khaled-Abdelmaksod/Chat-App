package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupMessage;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface GroupMessageDao {
    long create(GroupMessage groupMessage) throws SQLException;

    List<GroupMessage> findByGroupId(long groupId) throws SQLException;

    Optional<GroupMessage> findLastMessageByGroupId(long groupId) throws SQLException;

    Optional<GroupMessage> findById(long id) throws SQLException;
    boolean save(GroupMessage message) throws SQLException;
}
