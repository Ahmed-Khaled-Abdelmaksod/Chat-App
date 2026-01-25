package gov.iti.jets.service;

import gov.iti.jets.exception.AuthenticationException;
import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.dto.RegisterDto;
import gov.iti.jets.entity.Gender;
import gov.iti.jets.entity.User;
import gov.iti.jets.entity.UserStatus;
import gov.iti.jets.exception.AuthenticationException;
import gov.iti.jets.exception.ValidationException;
import jdk.jshell.Snippet;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class AuthService {

    private static final AuthService instance;
    static {
        instance = new AuthService();
    }
    private AuthService(){}
    public static AuthService getInstance(){
        return instance;
    }
    private final UserService userService = UserService.getInstance();
    public User register(RegisterDto request){

        if (request.getEmail() == null) {
            throw new ValidationException("Email is required");
        }

        if (request.getPassword() == null) {
            throw new ValidationException("Password is required");
        }

        if(request.getPhoneNumber() == null) {
            throw new ValidationException("Phone is required");
        }

        if (userService.findUserByPhone(request.getPhoneNumber()) != null) {
            throw new ValidationException("Phone already exists!");
        }

        if (userService.findUserByEmail(request.getEmail()) != null) {
            throw new ValidationException("Email already exists!");
        }

        if(
                request.getGender() == null ||
                (request.getGender().toUpperCase() != "MALE" &&
                request.getGender().toUpperCase() != "FEMALE")
        ) {
            throw new ValidationException("Invalid Gender!");
        }


        User user = new User();

        user.setPhoneNumber(request.getPhoneNumber());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());

        // hash password (never store raw)
        String hashedPass = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
        user.setPassword(hashedPass);

        user.setBio(request.getBio());
        user.setGender(Gender.valueOf(request.getGender().toUpperCase()));
        user.setStatus(UserStatus.valueOf("ONLINE_AVAILABLE"));
        user.setCountry(request.getCountry());

//        user.setDateOfBirth(request.getDateOfBirth());
//        user.setCreatedAt(LocalDateTime.now());

        try {
            return userService.addUser(user);
        } catch (Exception e) {
            return null;
        }
    }


    public User login(LoginDto loginDto) {

        if (loginDto.getPhoneNumber() == null) {
            throw new AuthenticationException("Phone number is required");
        }

        if (loginDto.getPassword() == null) {
            throw new AuthenticationException("Password is required");
        }

        User user = userService.findUserByPhone(loginDto.getPhoneNumber());

        if (user == null) {
            throw new AuthenticationException("Invalid phone number or password");
        }

        boolean matched = BCrypt.checkpw(
                loginDto.getPassword(),
                user.getPassword()
        );

        if (!matched) {
            throw new AuthenticationException("Invalid phone number or password");
        }

        return user;
    }

}


