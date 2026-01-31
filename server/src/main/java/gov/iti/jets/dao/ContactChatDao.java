package gov.iti.jets.dao;

import gov.iti.jets.entity.ContactChat;

import java.sql.SQLException;
import java.util.Optional;

public interface ContactChatDao {
    Optional<ContactChat> findById(long chatId) throws SQLException;

    Optional<ContactChat> findByParticipant(long userId) throws SQLException;

    java.util.List<ContactChat> findAllByParticipant(long userId) throws SQLException;

    Optional<ContactChat> findByBothUsers(long userId1, long userId2) throws SQLException;

    ContactChat create(long firstUserId, long secondUserId) throws SQLException;
}
