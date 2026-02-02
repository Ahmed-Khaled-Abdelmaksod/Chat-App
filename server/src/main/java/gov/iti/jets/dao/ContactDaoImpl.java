package gov.iti.jets.dao;

import gov.iti.jets.entity.Contact;
import gov.iti.jets.entity.ContactChat;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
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

    @Override
    public boolean save(Contact contact) {
        String sql = """
                INSERT INTO contacts 
                (owner_id,contact_id)
                VALUES (?,?)
                """;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, contact.getOwnerId());
            stmt.setLong(2, contact.getContactId());


            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                return true;
            } else {
                System.out.println("Couldn't save Contact");
            }


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return false;
    }
    }
