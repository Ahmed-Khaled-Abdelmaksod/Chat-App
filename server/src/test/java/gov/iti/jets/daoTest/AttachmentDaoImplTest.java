package gov.iti.jets.daoTest;

import gov.iti.jets.dao.AttachmentDao;
import gov.iti.jets.dao.AttachmentDaoImpl;
import gov.iti.jets.entity.Attachment;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

public class AttachmentDaoImplTest {
    static private AttachmentDao attachmentDao;

    @BeforeAll
    static void setUp(){
        attachmentDao = AttachmentDaoImpl.getInstance();
    }

    @Test
    @DisplayName("Test retrive query of Attachment by id")
    void TestFindById(){
        try{
            Optional<Attachment> attachment = attachmentDao.findById(1L);
            attachment.ifPresent(System.out::println);
            assertFalse(attachment.isEmpty(),"Failed to find Attachment with id=1");
        }
        catch(SQLException e){
            e.printStackTrace();
            System.out.println("Failed");
            fail();
        }
    }
}
