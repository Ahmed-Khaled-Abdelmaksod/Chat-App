package gov.iti.jets.exceptions;

import java.io.Serializable;

public class AuthenticationException extends RuntimeException implements Serializable {

    public AuthenticationException(String message){
        super(message);
    }
}
