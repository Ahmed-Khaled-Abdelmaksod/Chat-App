package gov.iti.jets.exceptions;

public class ContactChatNotFoundException extends RuntimeException{
    public ContactChatNotFoundException(String message){
        super(message);
    }
}
