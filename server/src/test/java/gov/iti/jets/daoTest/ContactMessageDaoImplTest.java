package gov.iti.jets.daoTest;

import gov.iti.jets.dao.ContactMessageDao;
import gov.iti.jets.dao.ContactMessageDaoImpl;
import gov.iti.jets.entity.ContactMessage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ContactMessageDaoImplTest {
    private static ContactMessageDao contactMessageDao;

    @BeforeAll
    static void setUp(){
        contactMessageDao = ContactMessageDaoImpl.getInstance();
    }
    @Test
    @DisplayName("Test retrieve query of ContactMessage by MessageId")
    void testFindById(){
        try{
            Optional<ContactMessage> contactMessage = contactMessageDao.findById(1L);
            contactMessage.ifPresent(System.out::println);
            assertFalse(contactMessage.isEmpty(),"Contact Message with Id 1 is not found");
        }
        catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }
    }
    @Test
    @DisplayName("Test retrieve query of ContactMessage by ChatId")
    void TestFindByChatId(){
        try{
            Optional<ContactMessage> contactMessage = contactMessageDao.findByChatId(1L);
            contactMessage.ifPresent(System.out::println);
            assertFalse(contactMessage.isEmpty(),"Failed to find Contact Message with Chatid=1");
        }
        catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }
    }
    @Test
    @DisplayName("Test retrieve query of ContactMessage by Content")
    void TestFindByContent(){
        try{
            Optional<ContactMessage> contactMessage = contactMessageDao.findByContent("Sarah");
            contactMessage.ifPresent(System.out::println);
            assertFalse(contactMessage.isEmpty(),"Failed to find Contact Message with content including Sarah");
        }
        catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }
    }
    @Test
    @DisplayName("Mark contact message as seen")
    void testMarkAsSeen(){
        try{
            boolean seenFlag = contactMessageDao.markAsSeen(1L);
            assertTrue(seenFlag,"Failed to mark message with id 1 as Seen");

            Optional<ContactMessage> contactMessage = contactMessageDao.findById(1L);
            assertTrue(contactMessage.get().isSeen(),"Failed to mark message with id 1 as Seen");
        }
        catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }
    }


}
