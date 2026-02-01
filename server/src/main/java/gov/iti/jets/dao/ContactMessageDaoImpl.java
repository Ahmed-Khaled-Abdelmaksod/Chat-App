package gov.iti.jets.dao;

import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContactMessageDaoImpl implements ContactMessageDao {

    /* Singleton */
    private static final ContactMessageDao instance;
    static {
        instance = new ContactMessageDaoImpl(DataSourceProvider.getMysqlDataSource());
    }

    public static ContactMessageDao getInstance() {
        return instance;
    }

    private final DataSource dataSource;

    public ContactMessageDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<ContactMessage> findById(long id) throws SQLException {
        String sql = """
                SELECT id,
                contact_chat_id,
                sender_id,
                content,
                attachment_id,
                sent_at,
                is_seen,
                seen_at
                from contact_messages
                WHERE id=?
                """;
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ContactMessage contactMessage = new ContactMessage();
                contactMessage.setId(rs.getLong("id"));
                contactMessage.setContactChatId(rs.getLong("contact_chat_id"));
                contactMessage.setSenderId(rs.getLong("sender_id"));
                contactMessage.setContent(rs.getString("content"));
                long attachmentId = rs.getLong("attachment_id");
                if (rs.wasNull())
                    contactMessage.setAttachmentId(null);
                else
                    contactMessage.setAttachmentId(attachmentId);
                contactMessage.setSentAt(rs.getTimestamp("sent_at"));
                contactMessage.setSeen(rs.getBoolean("is_seen"));
                contactMessage.setSeenAt(rs.getTimestamp("seen_at"));
                return Optional.of(contactMessage);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<ContactMessage> findAllByChatId(long chatId) throws SQLException {
        String sql = """
                SELECT id,
                contact_chat_id,
                sender_id,
                content,
                attachment_id,
                sent_at,
                is_seen,
                seen_at
                from contact_messages
                WHERE contact_chat_id = ?
                ORDER BY sent_at ASC
                """;
        List<ContactMessage> messages = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, chatId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ContactMessage contactMessage = new ContactMessage();
                contactMessage.setId(rs.getLong("id"));
                contactMessage.setContactChatId(rs.getLong("contact_chat_id"));
                contactMessage.setSenderId(rs.getLong("sender_id"));
                contactMessage.setContent(rs.getString("content"));
                contactMessage.setAttachmentId(rs.getLong("attachment_id"));
                contactMessage.setSentAt(rs.getTimestamp("sent_at"));
                contactMessage.setSeen(rs.getBoolean("is_seen"));
                contactMessage.setSeenAt(rs.getTimestamp("seen_at"));
                messages.add(contactMessage);
            }
        }
        return messages;
    }

    @Override
    public Optional<ContactMessage> findLastMessageByChatId(long id) throws SQLException {
        String sql = """
                SELECT id,
                contact_chat_id,
                sender_id,
                content,
                attachment_id,
                sent_at,
                is_seen,
                seen_at
                from contact_messages
                WHERE contact_chat_id = ?
                ORDER BY sent_at DESC
                LIMIT 1
                """;
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ContactMessage contactMessage = new ContactMessage();
                contactMessage.setId(rs.getLong("id"));
                contactMessage.setContactChatId(rs.getLong("contact_chat_id"));
                contactMessage.setSenderId(rs.getLong("sender_id"));
                contactMessage.setContent(rs.getString("content"));
                contactMessage.setAttachmentId(rs.getLong("attachment_id"));
                contactMessage.setSentAt(rs.getTimestamp("sent_at"));
                contactMessage.setSeen(rs.getBoolean("is_seen"));
                contactMessage.setSeenAt(rs.getTimestamp("seen_at"));
                return Optional.of(contactMessage);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<ContactMessage> findByContent(String keyword) throws SQLException {
        String sql = """
                SELECT id,
                contact_chat_id,
                sender_id,
                content,
                attachment_id,
                sent_at,
                is_seen,
                seen_at
                from contact_messages
                WHERE content LIKE ?
                """;
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ContactMessage contactMessage = new ContactMessage();
                contactMessage.setId(rs.getLong("id"));
                contactMessage.setContactChatId(rs.getLong("contact_chat_id"));
                contactMessage.setSenderId(rs.getLong("sender_id"));
                contactMessage.setContent(rs.getString("content"));
                contactMessage.setAttachmentId(rs.getLong("attachment_id"));
                contactMessage.setSentAt(rs.getTimestamp("sent_at"));
                contactMessage.setSeen(rs.getBoolean("is_seen"));
                contactMessage.setSeenAt(rs.getTimestamp("seen_at"));
                return Optional.of(contactMessage);
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean markAsSeen(long messageId) throws SQLException {
        String sql = """
                UPDATE contact_messages
                SET is_seen = true
                WHERE id=?
                """;
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, messageId);
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0)
                return true;

        }
        return false;
    }

    /**
     * @note : this save only handle text messages
     * @param message
     * @return
     * @throws SQLException
     */
    @Override
    public boolean save(ContactMessage message) throws SQLException {

        String sql = message.getAttachmentId() == null ?
                """
                INSERT INTO contact_messages
                (contact_chat_id, sender_id, content) VALUES (?, ?, ?);
                """
                :
                """
                INSERT INTO contact_messages
                (contact_chat_id, sender_id, attachment_id) VALUES (?, ?, ?);
                """;

        // Notice the second argument: Statement.RETURN_GENERATED_KEYS
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, message.getContactChatId());
            pstmt.setLong(2, message.getSenderId());
            if(message.getAttachmentId() == null) {
                pstmt.setString(3, message.getContent()) ;
            }
            else {
                pstmt.setLong(3, message.getAttachmentId());
            }

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Retrieve the ID generated by MySQL
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        // Reassign the ID to the object
                        message.setId(generatedKeys.getLong(1));
                        return true;
                    }
                }
            }
            return false;
        }
    }
}
