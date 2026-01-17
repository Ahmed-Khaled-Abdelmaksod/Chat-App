package gov.iti.jets.dao;

import gov.iti.jets.entity.GroupChats;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class GroupChatsDaoImpl implements GroupChatsDao{

    private static final GroupChatsDaoImpl instance;
    private final DataSource dataSource;
    static {
        instance = new GroupChatsDaoImpl(DataSourceProvider.getMysqlDataSource());
    }
    private GroupChatsDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    @Override
    public Optional<GroupChats> findById(Long id) throws SQLException {
        String sql = """
            SELECT 
                id,
                name,
                description,
                created_by,
                created_at
            From group_chats
            WHERE id = ?;
            """;
        try(Connection conn = dataSource.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1,id);

            ResultSet resultSet = stmt.executeQuery();
            if(resultSet.next()) {
                GroupChats groupChats = new GroupChats();
                groupChats.setId(id);
                groupChats.setName(resultSet.getString("name"));
                groupChats.setDescription(resultSet.getString("description"));
                groupChats.setCreatedBy(resultSet.getLong("created_by"));
                groupChats.setCreatedAt(resultSet.getTimestamp("created_at"));
                return Optional.of(groupChats);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<GroupChats> findAll() throws SQLException {
        return List.of();
    }

    @Override
    public boolean update(GroupChats groupChats) throws SQLException {
        return false;
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        return false;
    }

    public static GroupChatsDaoImpl getInstance() {
        return instance;
    }
}
