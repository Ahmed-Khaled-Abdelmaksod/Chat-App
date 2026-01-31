package gov.iti.jets.exceptions;

import java.io.Serializable;

public class ContactMessageNotFoundException extends RuntimeException implements Serializable {
    public ContactMessageNotFoundException(String message){
        super(message);
    }
}
