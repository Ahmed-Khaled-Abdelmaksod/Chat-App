package gov.iti.jets.dao;

import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.entity.GroupChats;

import java.util.List;
import java.util.Optional;
import java.sql.SQLException;

public interface ContactMessageDao {
    Optional<ContactMessage> findById(long id) throws SQLException;

    List<ContactMessage> findAllByChatId(long chatId) throws SQLException;

    Optional<ContactMessage> findLastMessageByChatId(long id) throws SQLException;

    Optional<ContactMessage> findByContent(String keyword) throws SQLException;

    boolean markAsSeen(long messageId) throws SQLException;

    boolean save(ContactMessage message) throws SQLException;

}
