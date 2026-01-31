package gov.iti.jets.dao;

import gov.iti.jets.entity.ContactChat;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.Optional;

public class ContactChatDaoImpl implements ContactChatDao {
    private static final ContactChatDao instance;
    static {
        instance = new ContactChatDaoImpl(DataSourceProvider.getMysqlDataSource());
    }

    public static ContactChatDao getInstance() {
        return instance;
    }

    private final DataSource dataSource;

    public ContactChatDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<ContactChat> findById(long chatId) throws SQLException {
        String sql = """
                SELECT id,
                first_user_id,
                second_user_id,
                created_at
                from contact_chats
                WHERE id=?
                """;
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, chatId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ContactChat contactChat = new ContactChat();
                contactChat.setContactChatId(rs.getLong("id"));
                contactChat.setFirstUserId(rs.getLong("first_user_id"));
                contactChat.setSecondUserId(rs.getLong("second_user_id"));
                contactChat.setCreatedAt(rs.getTimestamp("created_at"));
                return Optional.of(contactChat);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<ContactChat> findByParticipant(long userId) throws SQLException {
        String sql = """
                SELECT id,
                first_user_id,
                second_user_id,
                created_at
                from contact_chats
                WHERE first_user_id = ? OR
                second_user_id = ?
                """;
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ContactChat contactChat = new ContactChat();
                contactChat.setContactChatId(rs.getLong("id"));
                contactChat.setFirstUserId(rs.getLong("first_user_id"));
                contactChat.setSecondUserId(rs.getLong("second_user_id"));
                contactChat.setCreatedAt(rs.getTimestamp("created_at"));
                return Optional.of(contactChat);
            }
        }
        return Optional.empty();
    }

    @Override
    public java.util.List<ContactChat> findAllByParticipant(long userId) throws SQLException {
        String sql = """
                SELECT id,
                first_user_id,
                second_user_id,
                created_at
                from contact_chats
                WHERE first_user_id = ? OR
                second_user_id = ?
                """;
        java.util.List<ContactChat> chats = new java.util.ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ContactChat contactChat = new ContactChat();
                contactChat.setContactChatId(rs.getLong("id"));
                contactChat.setFirstUserId(rs.getLong("first_user_id"));
                contactChat.setSecondUserId(rs.getLong("second_user_id"));
                contactChat.setCreatedAt(rs.getTimestamp("created_at"));
                chats.add(contactChat);
            }
        }
        return chats;
    }

    @Override
    public Optional<ContactChat> findByBothUsers(long userId1, long userId2) throws SQLException {
        String sql = """
                SELECT id,
                first_user_id,
                second_user_id,
                created_at
                from contact_chats
                WHERE (first_user_id = ? AND second_user_id = ?)
                   OR (first_user_id = ? AND second_user_id = ?)
                """;
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId1);
            ps.setLong(2, userId2);
            ps.setLong(3, userId2);
            ps.setLong(4, userId1);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ContactChat contactChat = new ContactChat();
                contactChat.setContactChatId(rs.getLong("id"));
                contactChat.setFirstUserId(rs.getLong("first_user_id"));
                contactChat.setSecondUserId(rs.getLong("second_user_id"));
                contactChat.setCreatedAt(rs.getTimestamp("created_at"));
                return Optional.of(contactChat);
            }
        }
        return Optional.empty();
    }

    @Override
    public ContactChat create(long firstUserId, long secondUserId) throws SQLException {
        String sql = "INSERT INTO contact_chats (first_user_id, second_user_id) VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, firstUserId);
            ps.setLong(2, secondUserId);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return findById(rs.getLong(1)).orElseThrow();
            }
        }
        throw new SQLException("Failed to create contact chat");
    }
}
