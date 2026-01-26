package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupParticipant;
import gov.iti.jets.entity.GroupParticipantRole;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupParticipantsDaoImpl implements GroupParticipantsDao {
    private static final GroupParticipantsDao instance;
    private final DataSource dataSource;
    static {
        instance = new GroupParticipantsDaoImpl(DataSourceProvider.getMysqlDataSource());
    }

    private GroupParticipantsDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<GroupParticipant> findById(Long id) throws SQLException {
        String sql = """
                SELECT
                    id,
                    group_id,
                    user_id,
                    role,
                    joined_at
                From group_participants
                WHERE id = ?;
                """;
        try (Connection conn = dataSource.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);

            ResultSet resultSet = stmt.executeQuery();
            if (resultSet.next()) {
                GroupParticipant groupParticipant = new GroupParticipant();
                groupParticipant.setId(id);
                groupParticipant.setGroupId(resultSet.getLong("group_id"));
                groupParticipant.setRole(GroupParticipantRole.valueOf(resultSet.getString("role").toUpperCase()));
                groupParticipant.setUserId(resultSet.getLong("user_id"));
                groupParticipant.setJoinedAt(resultSet.getTimestamp("joined_at"));
                return Optional.of(groupParticipant);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<GroupParticipant> findAll() throws SQLException {

        List<GroupParticipant> groupParticipants = new ArrayList<>();
        String sql = """
                SELECT
                    id,
                    group_id,
                    user_id,
                    role,
                    joined_at
                From group_participants;
                """;
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet resultSet = stmt.executeQuery();
            while (resultSet.next()) {
                GroupParticipant groupParticipant = new GroupParticipant();
                groupParticipant.setId(resultSet.getLong("id"));
                groupParticipant.setGroupId(resultSet.getLong("group_id"));
                groupParticipant.setRole(GroupParticipantRole.valueOf(resultSet.getString("role").toUpperCase()));
                groupParticipant.setUserId(resultSet.getLong("user_id"));
                groupParticipant.setJoinedAt(resultSet.getTimestamp("joined_at"));
                groupParticipants.add(groupParticipant);
            }
            return groupParticipants;
        }
    }

    @Override
    public List<GroupParticipant> findGroupParticipants(Long groupId) throws SQLException {
        List<GroupParticipant> groupParticipants = new ArrayList<>();
        String sql = """
                SELECT
                    id,
                    group_id,
                    user_id,
                    role,
                    joined_at
                FROM group_participants
                WHERE group_id = ?
                """;
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, groupId);
            ResultSet resultSet = stmt.executeQuery();
            while (resultSet.next()) {
                GroupParticipant groupParticipant = new GroupParticipant();
                groupParticipant.setId(resultSet.getLong("id"));
                groupParticipant.setGroupId(resultSet.getLong("group_id"));
                groupParticipant.setRole(GroupParticipantRole.valueOf(resultSet.getString("role").toUpperCase()));
                groupParticipant.setUserId(resultSet.getLong("user_id"));
                groupParticipant.setJoinedAt(resultSet.getTimestamp("joined_at"));
                groupParticipants.add(groupParticipant);
            }
        }
        return groupParticipants;
    }

    @Override
    public List<GroupParticipant> findByUserId(Long userId) throws SQLException {
        String sql = "SELECT * FROM group_participants WHERE user_id = ?";
        return getGroupParticipants(userId, sql);
    }

    private List<GroupParticipant> getGroupParticipants(Long id, String sql) throws SQLException {
        List<GroupParticipant> groupParticipants = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet resultSet = stmt.executeQuery();
            while (resultSet.next()) {
                GroupParticipant groupParticipant = new GroupParticipant();
                groupParticipant.setId(resultSet.getLong("id"));
                groupParticipant.setGroupId(resultSet.getLong("group_id"));
                groupParticipant.setRole(GroupParticipantRole.valueOf(resultSet.getString("role").toUpperCase()));
                groupParticipant.setUserId(resultSet.getLong("user_id"));
                groupParticipant.setJoinedAt(resultSet.getTimestamp("joined_at"));
                groupParticipants.add(groupParticipant);
            }
        }
        return groupParticipants;
    }

    @Override
    public boolean isUserParticipant(Long groupId, Long userId) throws SQLException {
        String sql = "SELECT 1 FROM group_participants WHERE group_id = ? AND user_id = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, groupId);
            stmt.setLong(2, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean save(GroupParticipant participant) throws SQLException {

        String sql = "INSERT INTO group_participants (group_id, user_id, role) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, participant.getGroupId());
            pstmt.setLong(2, participant.getUserId());

            pstmt.setString(3, participant.getRole().name());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        participant.setId(generatedKeys.getLong(1));
                        return true;
                    }
                }
            }
            return false;
        }
    }

    @Override
    public boolean updateRole(GroupParticipant groupParticipant) throws SQLException {
        String sql = """
                UPDATE group_participants
                SET role = ?
                WHERE id = ?;
                """;
        try (Connection conn = dataSource.getConnection();

                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, groupParticipant.getRole().toString());
            stmt.setLong(2, groupParticipant.getId());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        String sql = """
                DELETE FROM group_participants
                WHERE id = ?;
                """;
        try (Connection conn = dataSource.getConnection();

                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public static GroupParticipantsDao getInstance() {
        return instance;
    }
}
