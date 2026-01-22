package gov.iti.jets.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
    public static String hashPassword(String plainPassword){
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }
    public static boolean verifyPassword(String plainPassword, String hashedPassword){
        if(hashedPassword == null || hashedPassword.isEmpty()){
            return false;
        }
        return BCrypt.checkpw(plainPassword,hashedPassword);
    }
}
