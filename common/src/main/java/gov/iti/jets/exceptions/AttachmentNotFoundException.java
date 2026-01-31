package gov.iti.jets.exceptions;

import java.io.Serializable;

public class AttachmentNotFoundException extends RuntimeException implements Serializable {
    public AttachmentNotFoundException(String message){
        super(message);
    }
}
