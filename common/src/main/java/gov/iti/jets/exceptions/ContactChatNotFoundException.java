package gov.iti.jets.exceptions;

import java.io.Serializable;

public class ContactChatNotFoundException extends RuntimeException implements Serializable {
    public ContactChatNotFoundException(String message){
        super(message);
    }
}
