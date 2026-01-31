package gov.iti.jets.daoTest;

import gov.iti.jets.dao.ContactChatDao;
import gov.iti.jets.dao.ContactChatDaoImpl;
import gov.iti.jets.dao.ContactDao;
import gov.iti.jets.dao.ContactDaoImpl;
import gov.iti.jets.dto.ContactDto;
import gov.iti.jets.entity.Contact;
import gov.iti.jets.entity.ContactChat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

public class ContactDaoImplTest {
        static private ContactDao contactDao;

        @BeforeAll
        static void setUp(){
            contactDao = ContactDaoImpl.getInstance();
        }

        @Test
        @DisplayName("Test retrive query of Contacts by OwnerId")
        void TestFindAllContacts(){
            try{
                List<Contact> contacts = contactDao.findAllContacts(4L);
                for(Contact c: contacts) System.out.println(c);
                assertFalse(contacts.isEmpty(),"Failed to find Contact Chat with Chatid=1");
            }
            catch(SQLException e){
                e.printStackTrace();
                System.out.println("Failed");
                fail();
            }
        }

    }
