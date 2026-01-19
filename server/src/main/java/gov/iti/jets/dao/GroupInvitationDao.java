package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupInvitation;
import gov.iti.jets.entity.InvitationStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface GroupInvitationDao {
    Optional<GroupInvitation> findById(Long id) throws SQLException;

    List<GroupInvitation> findByInviteeId(Long inviteeId) throws SQLException;

    List<GroupInvitation> findByInviterId(Long inviterId) throws SQLException;

    List<GroupInvitation> findByGroupId(Long groupId) throws SQLException;

    boolean create(GroupInvitation invitation) throws SQLException;

    boolean updateStatus(Long invitationId, InvitationStatus status) throws SQLException;

    boolean hasPendingInvitation(Long inviteeId, Long groupId) throws SQLException;

    boolean delete(Long id) throws SQLException;
}
