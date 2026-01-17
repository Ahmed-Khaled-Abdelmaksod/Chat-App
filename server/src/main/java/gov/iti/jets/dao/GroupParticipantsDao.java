package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupParticipant;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface GroupParticipantsDao {
    Optional<GroupParticipant> findById(Long id) throws SQLException;
    List<GroupParticipant> findAll() throws SQLException;
    List<GroupParticipant> findGroupParticipants(Long groupId) throws SQLException;
    boolean update(GroupParticipant groupParticipant) throws SQLException;
    boolean delete(Long id) throws SQLException;

}
