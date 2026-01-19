package gov.iti.jets.dao;

import gov.iti.jets.entity.ContactChat;

import java.sql.SQLException;
import java.util.Optional;

public interface ContactChatDao {
    Optional<ContactChat> findById(long chatId) throws SQLException;

    Optional<ContactChat> findByParticipant(long userId) throws SQLException;
}
