package gov.iti.jets.dao;

import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ContactMessageDaoImpl implements ContactMessageDao{

    /*Singleton*/
    private static final ContactMessageDao instance;
    static {
        instance = new ContactMessageDaoImpl(DataSourceProvider.getMysqlDataSource());
    }

    public static ContactMessageDao getInstance(){
        return instance;
    }

    private final DataSource dataSource;

    public ContactMessageDaoImpl(DataSource dataSource){
        this.dataSource = dataSource;
    }

    @Override
    public Optional<ContactMessage> findById(long id) throws SQLException {

        return Optional.empty();
    }

    @Override
    public Optional<ContactMessage> findByChatId(long id) throws SQLException {

        return Optional.empty();
    }

    @Override
    public Optional<ContactMessage> findByContent(String keyword) throws SQLException {

        return Optional.empty();
    }

    @Override
    public boolean markAsSeen(long messageId) throws SQLException {
        return false;
    }
}
