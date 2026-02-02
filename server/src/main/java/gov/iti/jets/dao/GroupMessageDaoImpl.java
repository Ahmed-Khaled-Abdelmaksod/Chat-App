package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupMessage;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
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

            if (groupMessage.getResourceId() == 0) { // Assuming 0 means null/no resource
                stmt.setObject(4, null);
            } else {
                stmt.setLong(4, groupMessage.getResourceId());
            }

            stmt.setTimestamp(5, groupMessage.getSentAt());

            int affectedRows = stmt.executeUpdate();

            // return the id of the created message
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
    public List<GroupMessage> findByGroupId(long groupId) throws SQLException {
        String sql = "SELECT * FROM group_messages WHERE group_id = ? ORDER BY sent_at";
        List<GroupMessage> messages = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, groupId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    GroupMessage msg = new GroupMessage();
                    msg.setId(rs.getLong("id"));
                    msg.setGroupId(rs.getLong("group_id"));
                    msg.setSenderId(rs.getLong("sender_id"));
                    msg.setContent(rs.getString("content"));
                    msg.setResourceId(rs.getLong("resource_id"));
                    msg.setSentAt(rs.getTimestamp("sent_at"));
                    messages.add(msg);
                }
            }
        }
        return messages;
    }

    @Override
    public Optional<GroupMessage> findLastMessageByGroupId(long groupId) throws SQLException {
        String sql = "SELECT * FROM group_messages WHERE group_id = ? ORDER BY sent_at DESC LIMIT 1";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, groupId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    GroupMessage msg = new GroupMessage();
                    msg.setId(rs.getLong("id"));
                    msg.setGroupId(rs.getLong("group_id"));
                    msg.setSenderId(rs.getLong("sender_id"));
                    msg.setContent(rs.getString("content"));
                    msg.setResourceId(rs.getLong("resource_id"));
                    msg.setSentAt(rs.getTimestamp("sent_at"));
                    return Optional.of(msg);
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<GroupMessage> findById(long id) throws SQLException {
        String sql = "SELECT * FROM group_messages WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    GroupMessage msg = new GroupMessage();
                    msg.setId(rs.getLong("id"));
                    msg.setGroupId(rs.getLong("group_id"));
                    msg.setSenderId(rs.getLong("sender_id"));
                    msg.setContent(rs.getString("content"));
                    msg.setResourceId(rs.getLong("resource_id"));
                    msg.setSentAt(rs.getTimestamp("sent_at"));
                    return Optional.of(msg);
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean save(GroupMessage message) throws SQLException {
        boolean isResourceMessage =
                    message.getContent() == null ||
                    message.getContent().isBlank() ||
                    message.getResourceId() > 0;

                String sql = !isResourceMessage ?
                    """
                    INSERT INTO group_messages (group_id , sender_id, content)
                    VALUES (?,?,?)
                    """
                :
                    """
                    INSERT INTO group_messages (group_id , sender_id, resource_id)
                    VALUES (?,?,?)
                    """;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setLong(1, message.getGroupId());
                pstmt.setLong(2, message.getSenderId());

                if(isResourceMessage)  pstmt.setLong(3, message.getResourceId());
                else pstmt.setString(3, message.getContent());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        message.setId(generatedKeys.getLong(1));
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
