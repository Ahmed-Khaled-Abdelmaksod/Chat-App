package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupMessage;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SeenGroupMessageDaoImpl implements SeenGroupMessageDao {
    private static final SeenGroupMessageDaoImpl instance;
    private final DataSource dataSource;

    static {
        instance = new SeenGroupMessageDaoImpl(DataSourceProvider.getMysqlDataSource());
    }

    private SeenGroupMessageDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public static SeenGroupMessageDaoImpl getInstance() {
        return instance;
    }

    @Override
    public boolean markMessageAsSeen(long messageId, long userId) throws SQLException {
        String sql = "INSERT INTO seen_group_messages (message_id, user_id, seen_at) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, messageId);
            stmt.setLong(2, userId);
            stmt.setTimestamp(3, new java.sql.Timestamp(System.currentTimeMillis()));

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean isSeenByUser(long messageId, long userId) throws SQLException {
        String sql = "SELECT 1 FROM seen_group_messages WHERE message_id = ? AND user_id = ?";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, messageId);
            stmt.setLong(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public int getSeenCountForMessage(long messageId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM seen_group_messages WHERE message_id = ?";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, messageId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public List<GroupMessage> getUnseenMessagesForUser(long userId, long groupId) throws SQLException {
        String sql = """
                SELECT gm.* FROM group_messages gm
                WHERE gm.group_id = ?
                AND gm.id NOT IN (
                    SELECT message_id FROM seen_group_messages WHERE user_id = ?
                )
                ORDER BY gm.sent_at
                """;

        List<GroupMessage> messages = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, groupId);
            stmt.setLong(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    GroupMessage msg = new GroupMessage();
                    msg.setId(rs.getLong("id"));
                    msg.setGroupId(rs.getLong("group_id"));
                    msg.setSenderId(rs.getLong("sender_id"));
                    msg.setContent(rs.getString("content"));
                    long resourceId = rs.getLong("resource_id");
                    msg.setResourceId(rs.wasNull() ? null : resourceId);
                    msg.setSentAt(rs.getTimestamp("sent_at"));
                    messages.add(msg);
                }
            }
        }
        return messages;
    }

    @Override
    public List<Long> getUsersWhoSawMessage(long messageId) throws SQLException {
        String sql = "SELECT user_id FROM seen_group_messages WHERE message_id = ?";
        List<Long> userIds = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, messageId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    userIds.add(rs.getLong("user_id"));
                }
            }
        }
        return userIds;
    }

    @Override
    public int getParticipantCountForGroup(long groupId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM group_participants WHERE group_id = ?";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, groupId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}
