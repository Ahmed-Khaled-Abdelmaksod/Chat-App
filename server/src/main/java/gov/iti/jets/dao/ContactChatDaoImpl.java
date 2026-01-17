package gov.iti.jets.dao;

import gov.iti.jets.entity.ContactChat;
import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ContactChatDaoImpl implements ContactChatDao {
    private static final ContactChatDao instance;
    static{
        instance = new ContactChatDaoImpl(DataSourceProvider.getMysqlDataSource());
    }
    public static ContactChatDao getInstance(){
        return instance;
    }
    private final DataSource dataSource;

    public ContactChatDaoImpl(DataSource dataSource){
        this.dataSource = dataSource;
    }

    @Override
    public Optional<ContactChat> findById(long chatId) throws SQLException {
        return Optional.empty();
    }

    @Override
    public Optional<ContactChat> findByParticipant(long userId) throws SQLException {
        return Optional.empty();
    }
}
