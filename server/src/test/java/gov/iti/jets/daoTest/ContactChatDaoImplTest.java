package gov.iti.jets.daoTest;

import gov.iti.jets.dao.ContactChatDao;
import gov.iti.jets.dao.ContactChatDaoImpl;
import gov.iti.jets.entity.ContactChat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

public class ContactChatDaoImplTest {
    static private ContactChatDao contactChatDao;

    @BeforeAll
    static void setUp(){
        contactChatDao = ContactChatDaoImpl.getInstance();
    }

    @Test
    @DisplayName("Test retrive query of ContactChat by Chatid")
    void TestFindById(){
        try{
            Optional<ContactChat> contactChat = contactChatDao.findById(1L);
            contactChat.ifPresent(System.out::println);
            assertFalse(contactChat.isEmpty(),"Failed to find Contact Chat with Chatid=1");
        }
        catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }
    }

    @Test
    @DisplayName("Test retrive query of ContactChat by (first)participant Id")
    void TestFindByFirstParticipant(){
        try{
            Optional<ContactChat> contactChat = contactChatDao.findByParticipant(1L);
            contactChat.ifPresent(System.out::println);
            assertFalse(contactChat.isEmpty(),"Failed to find Contact Chat with partcipant id=1");
        }
        catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }
    }
    @Test
    @DisplayName("Test retrive query of ContactChat by (second)participant Id")
    void TestFindBySecondParticipant(){
        try{
            Optional<ContactChat> contactChat = contactChatDao.findByParticipant(2L);
            contactChat.ifPresent(System.out::println);
            assertFalse(contactChat.isEmpty(),"Failed to find Contact Chat with partcipant id=2");
        }
        catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }
    }



}
