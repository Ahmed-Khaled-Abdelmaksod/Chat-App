package gov.iti.jets.dao;

import gov.iti.jets.entity.Invitation;
import gov.iti.jets.enums.InvitationStatus;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InvitationDaoImpl implements InvitationDao {

    public static final InvitationDao instance;
    private final DataSource dataSource;

    static {
        instance = new InvitationDaoImpl(DataSourceProvider.getMysqlDataSource());
    }

    private InvitationDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public static InvitationDao getInstance() {
        return instance;
    }

    @Override
    public List<Invitation> findPendingByPhone(String phone) throws SQLException {
        String sql = "SELECT id,sender_id,phone_number,created_at FROM invitations where phone_number= ? AND status='PENDING' ";
        List<Invitation> invitationList = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             stmt.setString(1, phone);
             try(ResultSet rs = stmt.executeQuery()) {

                 while (rs.next()) {
                     Invitation invitation = new Invitation();
                     invitation.setId(rs.getLong("id"));
                     invitation.setSenderId(rs.getLong("sender_id"));
                     invitation.setPhoneNumber(rs.getString("phone_number"));
                     invitation.setCreatedAt( (rs.getTimestamp("created_at")).toLocalDateTime() );
                     invitation.setStatus(InvitationStatus.PENDING);
                     invitationList.add(invitation);

                 }
             }
            return invitationList;
        }
    }

    @Override
    public Optional<Invitation> findById(Long id) throws SQLException {
        String sql = "SELECT id,sender_id,phone_number,status, created_at FROM invitations where id= ?";
        Invitation invitation = new Invitation();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if(rs.next()){
                invitation.setId(rs.getLong("id"));
                invitation.setSenderId(rs.getLong("sender_id"));
                invitation.setPhoneNumber(rs.getString("phone_number"));
                invitation.setCreatedAt( (rs.getTimestamp("created_at")).toLocalDateTime() );
                String statusStr = rs.getString("status");
                if (statusStr != null) {
                    invitation.setStatus(InvitationStatus.valueOf(statusStr.toUpperCase()));
                }
                return Optional.of(invitation);
            }
            else{
                System.out.println("Couldn't find invitation with id: "+ id);
            }

            return Optional.empty();
        }
    }

    @Override
    public Optional<Invitation> findBySenderId_Phone(Long senderId, String phone) throws SQLException {
        String sql = "SELECT id,sender_id,phone_number,status, created_at FROM invitations where sender_id= ? AND phone_number=?";
        Invitation invitation = new Invitation();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, senderId);
            stmt.setString(2, phone);

            try(ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    invitation.setId(rs.getLong("id"));
                    invitation.setSenderId(rs.getLong("sender_id"));
                    invitation.setPhoneNumber(rs.getString("phone_number"));
                    invitation.setCreatedAt( (rs.getTimestamp("created_at")).toLocalDateTime() );
                    String statusStr = rs.getString("status");
                    if (statusStr != null) {
                        invitation.setStatus(InvitationStatus.valueOf(statusStr.toUpperCase()));
                    }
                    return Optional.of(invitation);
                } else {
                    System.out.println("Couldn't find invitation with Sender id: " + senderId);
                }
            }
            return Optional.empty();
        }
    }

    @Override
    public void updateStatus(Long invitationId, InvitationStatus invitationStatus) {
        String sql = "UPDATE invitations set status= ? where id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, invitationStatus.name());
            stmt.setLong(2, invitationId);
            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                return;
            } else {
                System.out.println("Couldn't update status");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public Long createInvitation(Invitation invitation) throws SQLException {
        String sql = "INSERT INTO invitations (sender_id, phone_number, status) VALUES(?,?,?) ";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, invitation.getSenderId());
            stmt.setString(2, invitation.getPhoneNumber());
            if (invitation.getStatus() != null) {
                stmt.setString(3, invitation.getStatus().name());
            } else {
                stmt.setString(3, "PENDING"); // Or some default
            }
            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        Long invitationId = generatedKeys.getLong(1);
                        invitation.setId(invitationId);
                        return invitationId;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public void deleteInvitation(Long id) throws SQLException {
        String sql = "DELETE FROM invitations WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Invitation with id= "+ id +" is deleted");
            }
        }

    }

}
