package gov.iti.jets.exceptions;

import java.io.Serializable;

public class EntityNotFoundException extends RuntimeException implements Serializable {
    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
