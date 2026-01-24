package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupChats;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface GroupChatsDao {
    Optional<GroupChats> findById(Long id) throws SQLException;
    List<GroupChats> findAll() throws SQLException;
    boolean save(GroupChats group) throws SQLException;
    boolean update(GroupChats groupChats) throws SQLException;
    boolean delete(Long id) throws SQLException;
    long getCount() throws SQLException;
}
