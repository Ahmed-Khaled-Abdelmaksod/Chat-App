package gov.iti.jets.service;

import gov.iti.jets.exceptions.AuthenticationException;
import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.dto.RegisterDto;
import gov.iti.jets.entity.Gender;
import gov.iti.jets.entity.User;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.exceptions.ValidationException;
import gov.iti.jets.commonutil.FileUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;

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
    public User register(RegisterDto request) {

        if (request.getEmail() == null) {
            throw new ValidationException("Email is required");
        }

        if (request.getPassword() == null) {
            throw new ValidationException("Password is required");
        }

        if(request.getPhoneNumber() == null) {
            throw new ValidationException("Phone is required");
        }

        if(
                (request.getGender() == null) ||
                    (!request.getGender().equalsIgnoreCase("MALE") &&
                    !request.getGender().equalsIgnoreCase("FEMALE")
                    )
        ) {
            throw new ValidationException("Invalid Gender!");
        }

        User user = new User();

        user.setPhoneNumber(request.getPhoneNumber());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());

        String hashedPass = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
        user.setPassword(hashedPass);

        user.setBio(request.getBio());
        user.setGender(Gender.valueOf(request.getGender().toUpperCase()));
        user.setStatus(UserStatus.valueOf("ONLINE_AVAILABLE"));
        user.setCountry(request.getCountry());
        user.setDateOfBirth(request.getDateOfBirth());

        user = userService.addUser(user);

        if(request.getProfilePicture() != null)
        {
            String url = null;
            try {
                url = FileUtil.saveProfilePicture(request.getProfilePicture());
            } catch (IOException e) {
                e.printStackTrace();
            }

            if(url != null) {
                userService.updatePictureUrl(url, user.getId());
                user.setPictureUrl(url);
            }
        }


        return user;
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


