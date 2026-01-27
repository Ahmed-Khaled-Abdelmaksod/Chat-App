package gov.iti.jets.exceptions;

public class ContactMessageNotFoundException extends RuntimeException{
    public ContactMessageNotFoundException(String message){
        super(message);
    }
}
