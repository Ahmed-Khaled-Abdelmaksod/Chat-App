package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupMessage;

import java.sql.SQLException;
import java.util.List;

public interface GroupMessageDao {
    int create(GroupMessage groupMessage) throws SQLException;

    List<GroupMessage> findByGroupId(int groupId) throws SQLException;
}
