package gov.iti.jets.exceptions;

import java.io.Serializable;

public class DatabaseOperationException extends RuntimeException implements Serializable {
    public DatabaseOperationException(String message) {
        super(message);
    }

    public DatabaseOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
