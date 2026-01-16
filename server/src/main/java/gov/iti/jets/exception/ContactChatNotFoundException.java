package gov.iti.jets.exception;

public class ContactChatNotFoundException extends RuntimeException{
    public ContactChatNotFoundException(String message){
        super(message);
    }
}
