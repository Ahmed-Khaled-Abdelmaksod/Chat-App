package gov.iti.jets.exception;

public class ContactMessageNotFoundException extends RuntimeException{
    public ContactMessageNotFoundException(String message){
        super(message);
    }
}
