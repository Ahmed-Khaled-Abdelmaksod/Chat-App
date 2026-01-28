package gov.iti.jets.rmiservicesTest;

import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.dto.RegisterDto;
import gov.iti.jets.dto.UserDto;
import gov.iti.jets.exceptions.AuthenticationException;
import gov.iti.jets.exceptions.ValidationException;
import gov.iti.jets.interfaces.Authentication.AuthServiceInt;
import gov.iti.jets.rmiservices.AuthServiceGetter;
//import gov.iti.jets.service.UserService;
import org.junit.jupiter.api.*;

import java.rmi.RemoteException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AuthServiceTest {

    private AuthServiceInt authService ;
//    private UserService userService;
    @BeforeAll
    void setup() {
        authService = AuthServiceGetter.getAuthService();
    }

    @Test
    @Order(1)
    void register_shouldCreateUserSuccessfully() throws RemoteException {

        RegisterDto dto = validRegisterDto();

        UserDto user = authService.Register(dto);

        assertNotNull(user);
        assertNotNull(user.getId());
        assertEquals(dto.getPhoneNumber(), user.getPhoneNumber());
        assertEquals(dto.getEmail(), user.getEmail());
    }

    @Test
    @Order(2)
    void register_duplicatePhone_shouldThrowException() throws RemoteException {

        RegisterDto dto = validRegisterDto();

        authService.Register(dto);

        assertThrows(ValidationException.class,
                () -> authService.Register(dto));
    }

    @Test
    @Order(3)
    void register_missingEmail_shouldThrowException() throws RemoteException{

        RegisterDto dto = validRegisterDto();
        dto.setEmail(null);

        assertThrows(ValidationException.class,
                () -> authService.Register(dto));
    }

    // ---------------- login() ----------------

    @Test
    @Order(4)
    void login_shouldReturnUser_whenPasswordCorrect() throws RemoteException {

        RegisterDto dto = validRegisterDto();
        authService.Register(dto);

        LoginDto login = new LoginDto();
        login.setPhoneNumber(dto.getPhoneNumber());
        login.setPassword(dto.getPassword());

        UserDto user = authService.Login(login);

        assertNotNull(user);
        assertEquals(dto.getPhoneNumber(), user.getPhoneNumber());
    }

    @Test
    @Order(5)
    void login_shouldThrowsException_whenPasswordIncorrect() throws RemoteException {

        RegisterDto dto = validRegisterDto();
        authService.Register(dto);

        LoginDto login = new LoginDto();
        login.setPhoneNumber(dto.getPhoneNumber());
        login.setPassword("wrong-password");

        assertThrows(AuthenticationException.class,
                () -> authService.Login(login));
    }

    @Test
    @Order(6)
    void login_shouldThrowsException_whenUserEmptyPhone() {

        LoginDto login = new LoginDto();
        login.setPassword("123");

        assertThrows(AuthenticationException.class,
                () -> authService.Login(login));
    }

    @Test
    @Order(7)
    void login_shouldReturnNull_whenUserNotFound() {

        LoginDto login = new LoginDto();
        login.setPhoneNumber("0999999999");
        login.setPassword("123");

        assertThrows(AuthenticationException.class,
                () -> authService.Login(login));
    }

    @Test
    @Order(8)
    void login_shouldThrowsException_whenUserEmptyPassword() {

        LoginDto login = new LoginDto();
        login.setPhoneNumber("0999999999");

        assertThrows(AuthenticationException.class,
                () -> authService.Login(login));
    }

    // ---------------- helpers ----------------

    private RegisterDto validRegisterDto() {
        RegisterDto dto = new RegisterDto();
        dto.setPhoneNumber("010" + System.nanoTime()); // unique every test
        dto.setEmail("user" + System.nanoTime() + "@test.com");
        dto.setPassword("123456");
        dto.setGender("MALE");
        dto.setFirstName("Test");
        dto.setLastName("User");
        dto.setCountry("Egypt");
        dto.setBio("Test bio");
        dto.setDateOfBirth(LocalDate.now());

        return dto;
    }

//    private void cleanDatabase() {
//        userService.cleanDB();
//    }
}
