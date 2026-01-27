package gov.iti.jets.exceptions;

public class AttachmentNotFoundException extends RuntimeException{
    public AttachmentNotFoundException(String message){
        super(message);
    }
}
