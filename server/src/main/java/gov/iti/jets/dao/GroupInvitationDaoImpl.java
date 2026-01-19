package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupInvitation;
import gov.iti.jets.entity.InvitationStatus;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupInvitationDaoImpl implements GroupInvitationDao {

    private static final GroupInvitationDao instance;
    private final DataSource dataSource;

    static {
        instance = new GroupInvitationDaoImpl(DataSourceProvider.getMysqlDataSource());
    }

    private GroupInvitationDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public static GroupInvitationDao getInstance() {
        return instance;
    }

    @Override
    public Optional<GroupInvitation> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM group_invitations WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(
                    new GroupInvitation(
                            rs.getLong("id"),
                            rs.getLong("inviter_id"),
                            rs.getLong("invitee_id"),
                            rs.getLong("target_group_id"),
                            InvitationStatus.valueOf(rs.getString("status")),
                            rs.getTimestamp("created_at"),
                            rs.getTimestamp("responded_at"))
                );
            }
        }
        return Optional.empty();
    }

    @Override
    public List<GroupInvitation> findByInviteeId(Long inviteeId) throws SQLException {
        String sql = "SELECT * FROM group_invitations WHERE invitee_id = ?";
        return getGroupInvitations(inviteeId, sql);
    }

    @Override
    public List<GroupInvitation> findByInviterId(Long inviterId) throws SQLException {
        String sql = "SELECT * FROM group_invitations WHERE inviter_id = ?";
        return getGroupInvitations(inviterId, sql);
    }

    @Override
    public List<GroupInvitation> findByGroupId(Long groupId) throws SQLException {
        String sql = "SELECT * FROM group_invitations WHERE target_group_id = ?";
        return getGroupInvitations(groupId, sql);
    }

    private List<GroupInvitation> getGroupInvitations(Long id, String sql) throws SQLException {
        List<GroupInvitation> invitations = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                invitations.add(
                        new GroupInvitation(
                                rs.getLong("id"),
                                rs.getLong("inviter_id"),
                                rs.getLong("invitee_id"),
                                rs.getLong("target_group_id"),
                                InvitationStatus.valueOf(rs.getString("status")),
                                rs.getTimestamp("created_at"),
                                rs.getTimestamp("responded_at"))
                );
            }
        }
        return invitations;
    }

    @Override
    public boolean create(GroupInvitation invitation) throws SQLException {
        String sql = "INSERT INTO group_invitations (inviter_id, invitee_id, target_group_id, status, created_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, invitation.getInviterId());
            stmt.setLong(2, invitation.getInviteeId());
            stmt.setLong(3, invitation.getTargetGroupId());
            stmt.setString(4, invitation.getStatus().name());
            stmt.setTimestamp(5, invitation.getCreatedAt());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        invitation.setId(generatedKeys.getLong(1));
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean updateStatus(Long invitationId, InvitationStatus status) throws SQLException {
        String sql = "UPDATE group_invitations SET status = ?, responded_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setLong(2, invitationId);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hasPendingInvitation(Long inviteeId, Long groupId) throws SQLException {
        String sql = "SELECT 1 FROM group_invitations WHERE invitee_id = ? AND target_group_id = ? AND status = 'PENDING'";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, inviteeId);
            stmt.setLong(2, groupId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM group_invitations WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

}
