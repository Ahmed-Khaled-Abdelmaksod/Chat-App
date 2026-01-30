package gov.iti.jets.exceptions;

import java.io.Serializable;

public class EntityAlreadyExistsException extends RuntimeException implements Serializable {
    public EntityAlreadyExistsException(String message) {
        super(message);
    }

    public EntityAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
