package gov.iti.jets.interfaces;

import gov.iti.jets.dto.InvitationDto;
import gov.iti.jets.enums.InvitationStatus;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.List;

public interface InvitationService extends Remote {
    Long createInvitation(InvitationDto invitationDto) throws SQLException, RemoteException;
    List<InvitationDto> getPendingInvitations(String phoneNumber) throws SQLException, RemoteException;
    void updateStatus(Long invitationId, InvitationStatus status) throws SQLException, RemoteException;
    void deleteInvitation(Long id) throws SQLException,RemoteException;
    void ping() throws RemoteException;
}
