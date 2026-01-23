package gov.iti.jets.daoTest;

import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
public class UsetDaoImplTest {
    static private UserDao userDao;
    @BeforeAll
    static void setUp() {
        userDao = UserDaoImpl.getInstance();
    }
    @Test
    void testGetCount() {
        try {
            assert (userDao.getCount() > 0);
        } catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }
}
