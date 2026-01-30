package gov.iti.jets.exceptions;

import java.io.Serializable;

public class UserNotFoundException extends RuntimeException implements Serializable {

    public UserNotFoundException(String message) {
        super(message);
    }
}
