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
    public int create(GroupMessage groupMessage) throws SQLException {
        String sql = "INSERT INTO group_messages (group_id, sender_id, content, resource_id, sent_at) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, groupMessage.getGroupId());
            stmt.setInt(2, groupMessage.getSenderId());
            stmt.setString(3, groupMessage.getContent());

            if (groupMessage.getResourceId() == 0) { // Assuming 0 means null/no resource
                stmt.setObject(4, null);
            } else {
                stmt.setInt(4, groupMessage.getResourceId());
            }

            stmt.setTimestamp(5, groupMessage.getSentAt());

            int affectedRows = stmt.executeUpdate();
            
            // return the id of the created message
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        }
        return -1;
    }

    @Override
    public List<GroupMessage> findByGroupId(int groupId) throws SQLException {
        String sql = "SELECT * FROM group_messages WHERE group_id = ? ORDER BY sent_at";
        List<GroupMessage> messages = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, groupId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    GroupMessage msg = new GroupMessage();
                    msg.setId(rs.getInt("id"));
                    msg.setGroupId(rs.getInt("group_id"));
                    msg.setSenderId(rs.getInt("sender_id"));
                    msg.setContent(rs.getString("content"));
                    msg.setResourceId(rs.getInt("resource_id"));
                    msg.setSentAt(rs.getTimestamp("sent_at"));
                    messages.add(msg);
                }
            }
        }
        return messages;
    }
}
