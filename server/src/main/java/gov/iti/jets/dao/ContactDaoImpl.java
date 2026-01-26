package gov.iti.jets.dao;

import gov.iti.jets.entity.Contact;
import gov.iti.jets.entity.ContactChat;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContactDaoImpl implements ContactDao{
    private static final ContactDaoImpl instance;
    static{
        instance = new ContactDaoImpl(DataSourceProvider.getMysqlDataSource());
    }
    private final DataSource dataSource;

    public static ContactDaoImpl getInstance() {
        return instance;
    }

    public ContactDaoImpl(DataSource dataSource){
        this.dataSource = dataSource;
    }
    @Override
    public List<Contact> findAllContacts(long ownerId) throws SQLException {
        String sql = """
                SELECT 
                owner_id,
                contact_id,
                category,
                created_at
                from contacts
                WHERE owner_id=?
                """;
        List<Contact> contacts = new ArrayList<>();

        try(Connection conn = dataSource.getConnection()){
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1,ownerId);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                Contact contact = new Contact();
                contact.setOwnerId(rs.getLong("owner_id"));
                contact.setContactId(rs.getLong("contact_id"));
                contact.setCategory(rs.getString("category"));
                contact.setCreatedAt(rs.getTimestamp("created_at"));
                contacts.add(contact);
            }
        }
        return contacts;
    }

}
