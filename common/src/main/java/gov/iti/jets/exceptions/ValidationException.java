package gov.iti.jets.exceptions;

import java.io.Serializable;

public class ValidationException extends RuntimeException implements Serializable {
    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}