package gov.iti.jets.daoTest;

import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.dto.RegisterDto;
import gov.iti.jets.entity.Gender;
import gov.iti.jets.entity.User;
import gov.iti.jets.exception.AuthenticationException;
import gov.iti.jets.exception.ValidationException;
import gov.iti.jets.service.AuthService;
import gov.iti.jets.service.UserService;
import org.junit.jupiter.api.*;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;
    private UserService userService;
    @BeforeEach
    void setup() {
        authService = AuthService.getInstance();
        userService = UserService.getInstance();
    }
        @Test
        @Order(1)
        void register_shouldCreateUserSuccessfully() {

            RegisterDto dto = validRegisterDto();

            User user = authService.register(dto);

            assertNotNull(user);
            assertNotNull(user.getId());
            assertEquals(dto.getPhoneNumber(), user.getPhoneNumber());
            assertEquals(dto.getEmail(), user.getEmail());
        }

        @Test
        @Order(2)
        void register_duplicatePhone_shouldThrowException() {

            RegisterDto dto = validRegisterDto();

            authService.register(dto);

            assertThrows(ValidationException.class,
                    () -> authService.register(dto));
        }

        @Test
        @Order(3)
        void register_missingEmail_shouldThrowException() {

            RegisterDto dto = validRegisterDto();
            dto.setEmail(null);

            assertThrows(ValidationException.class,
                    () -> authService.register(dto));
        }

        // ---------------- login() ----------------

        @Test
        @Order(4)
        void login_shouldReturnUser_whenPasswordCorrect() {

            RegisterDto dto = validRegisterDto();
            authService.register(dto);

            LoginDto login = new LoginDto();
            login.setPhoneNumber(dto.getPhoneNumber());
            login.setPassword(dto.getPassword());

            User user = authService.login(login);

            assertNotNull(user);
            assertEquals(dto.getPhoneNumber(), user.getPhoneNumber());
        }

        @Test
        @Order(5)
        void login_shouldThrowsException_whenPasswordIncorrect() {

            RegisterDto dto = validRegisterDto();
            authService.register(dto);

            LoginDto login = new LoginDto();
            login.setPhoneNumber(dto.getPhoneNumber());
            login.setPassword("wrong-password");

            assertThrows(AuthenticationException.class,
                    () -> authService.login(login));
        }

        @Test
        @Order(6)
        void login_shouldThrowsException_whenUserEmptyPhone() {

            LoginDto login = new LoginDto();
            login.setPassword("123");

            assertThrows(AuthenticationException.class,
                    () -> authService.login(login));
        }

    @Test
    @Order(7)
    void login_shouldReturnNull_whenUserNotFound() {

        LoginDto login = new LoginDto();
        login.setPhoneNumber("0999999999");
        login.setPassword("123");

        assertThrows(AuthenticationException.class,
                () -> authService.login(login));
    }

    @Test
    @Order(8)
    void login_shouldThrowsException_whenUserEmptyPassword() {

        LoginDto login = new LoginDto();
        login.setPhoneNumber("0999999999");

        assertThrows(AuthenticationException.class,
                () -> authService.login(login));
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

        private void cleanDatabase() {
            userService.cleanDB();
        }
    }
