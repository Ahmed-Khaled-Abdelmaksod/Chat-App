package gov.iti.jets.dao;

import gov.iti.jets.entity.Invitation;
import gov.iti.jets.enums.InvitationStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface InvitationDao {
    Optional<Invitation> findById(Long id) throws SQLException;
    Optional<Invitation> findBySenderId_Phone(Long senderId, String phone) throws SQLException;
    void updateStatus(Long invitationId, InvitationStatus invitationStatus);
    Long createInvitation(Invitation invitation) throws SQLException;
    void deleteInvitation(Long id) throws SQLException;
    List<Invitation> findPendingByPhone(String Phone) throws SQLException;



}
