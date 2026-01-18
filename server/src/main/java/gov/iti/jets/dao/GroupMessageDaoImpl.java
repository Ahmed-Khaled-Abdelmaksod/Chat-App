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
import java.util.Optional;

public class GroupMessageDaoImpl implements GroupMessageDao {

    private static final GroupMessageDaoImpl instance;
    private final DataSource dataSource;

    static {
        instance = new GroupMessageDaoImpl(DataSourceProvider.getMysqlDataSource());
    }

    private GroupMessageDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public static GroupMessageDaoImpl getInstance() {
        return instance;
    }

    @Override
    public long create(GroupMessage groupMessage) throws SQLException {
        String sql = "INSERT INTO group_messages (group_id, sender_id, content, resource_id, sent_at) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, groupMessage.getGroupId());
            stmt.setLong(2, groupMessage.getSenderId());
            stmt.setString(3, groupMessage.getContent());

            if (groupMessage.getResourceId() == null) {
                stmt.setNull(4, java.sql.Types.BIGINT);
            } else {
                stmt.setLong(4, groupMessage.getResourceId());
            }

            stmt.setTimestamp(5, groupMessage.getSentAt());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getLong(1);
                    }
                }
            }
        }
        return -1;
    }

    @Override
    public Optional<GroupMessage> findById(long messageId) throws SQLException {
        String sql = "SELECT * FROM group_messages WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, messageId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToGroupMessage(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<GroupMessage> findByGroupId(long groupId) throws SQLException {
        String sql = "SELECT * FROM group_messages WHERE group_id = ? ORDER BY sent_at";
        List<GroupMessage> messages = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, groupId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapResultSetToGroupMessage(rs));
                }
            }
        }
        return messages;
    }


    private GroupMessage mapResultSetToGroupMessage(ResultSet rs) throws SQLException {
        GroupMessage msg = new GroupMessage();
        msg.setId(rs.getLong("id"));
        msg.setGroupId(rs.getLong("group_id"));
        msg.setSenderId(rs.getLong("sender_id"));
        msg.setContent(rs.getString("content"));
        long resourceId = rs.getLong("resource_id");
        msg.setResourceId(rs.wasNull() ? null : resourceId);
        msg.setSentAt(rs.getTimestamp("sent_at"));
        return msg;
    }
}
