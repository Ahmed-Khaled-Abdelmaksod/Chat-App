package gov.iti.jets.daoTest;

import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import gov.iti.jets.enums.Gender;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Map;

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
            assert (userDao.getCount() > -1);
        } catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }
    @Test
    void testGetGenderCount() {
        UserDao userDao = UserDaoImpl.getInstance();
        try {
            Map<Gender,Long> genderData= userDao.getGenderCount();
            genderData.forEach(
                    (gender, count) -> {
                        System.out.println(gender + " : " + count);
                    }
            );
            assertFalse(genderData.isEmpty());
        } catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }
    @Test
    void testGetCountryCount() {
        UserDao userDao = UserDaoImpl.getInstance();
        try {
            Map<String,Long> countryData= userDao.getCountryCount();
            countryData.forEach(
                    (country, count) -> {
                        System.out.println(country + " : " + count);
                    }
            );
            assertFalse(countryData.isEmpty());
        } catch (SQLException e) {
            e.printStackTrace();
            fail();
        }
    }
}
