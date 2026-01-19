package gov.iti.jets.service;

import gov.iti.jets.dao.ContactMessageDao;
import gov.iti.jets.dao.ContactMessageDaoImpl;
import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.exception.ContactMessageNotFoundException;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Optional;

public class ContactMessageService {
    private static final ContactMessageService instance;

    static {
        instance = new ContactMessageService(ContactMessageDaoImpl.getInstance());
    }

    public static ContactMessageService getInstance() {
        return instance;
    }

    public final ContactMessageDao contactMessageDao;


    public ContactMessageService(ContactMessageDao contactMessageDao) {
        this.contactMessageDao = contactMessageDao;
    }

    public ContactMessage findById(long id) {
        try {
            Optional<ContactMessage> contactMessageOptional = contactMessageDao.findById(id);
            if (contactMessageOptional.isPresent()) {
                return contactMessageOptional.get();
            } else {
                throw new ContactMessageNotFoundException("Contact Message with id= " + id + "is not found");
            }
        } catch (SQLException e) {

        }
        return null;
    }

    public ContactMessage findByChatId(long id) throws SQLException {
        try {
            Optional<ContactMessage> contactMessageOptional = contactMessageDao.findByChatId(id);
            if (contactMessageOptional.isPresent()) {
                return contactMessageOptional.get();
            } else {
                throw new ContactMessageNotFoundException("Contact Message with ChatId= " + id + "is not found");
            }
        } catch (SQLException e) {

        }
        return null;
    }

    public ContactMessage findByContent(String keyword) throws SQLException {
        try {
            Optional<ContactMessage> contactMessageOptional = contactMessageDao.findByContent(keyword);
            if (contactMessageOptional.isPresent()) {
                return contactMessageOptional.get();
            } else {
                throw new ContactMessageNotFoundException("Contact Message with content " + keyword + "is not found");
            }
        } catch (SQLException e) {

        }

        return null;
    }
    public boolean markAsSeen(long messageId) throws SQLException {
        try {
            boolean marked = contactMessageDao.markAsSeen(messageId);
            if(marked) return true;
            else {
                throw new ContactMessageNotFoundException("Contact Message with messageId " + messageId + "is not found");
            }
        } catch (SQLException e) {

        }

        return false;
    }


    }