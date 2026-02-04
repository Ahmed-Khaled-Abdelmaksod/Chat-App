package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupParticipant;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface GroupParticipantsDao {
    Optional<GroupParticipant> findById(Long id) throws SQLException;

    List<GroupParticipant> findAll() throws SQLException;

    List<String> findGroupParticipantsPhoneNumbers(Long groupId) throws SQLException;

    boolean isUserParticipant(Long groupId, Long userId) throws SQLException;

    public boolean save(GroupParticipant participant) throws SQLException;

    boolean updateRole(GroupParticipant groupParticipant) throws SQLException;

    boolean delete(Long id) throws SQLException;

    List<GroupParticipant> findByUserId(Long userId) throws SQLException;
}
