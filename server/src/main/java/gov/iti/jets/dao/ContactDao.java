package gov.iti.jets.dao;

import gov.iti.jets.entity.Contact;

import java.sql.SQLException;
import java.util.List;

public interface ContactDao {
    List<Contact> findAllContacts(long ownerId) throws SQLException;
    boolean save(Contact contact);

}
