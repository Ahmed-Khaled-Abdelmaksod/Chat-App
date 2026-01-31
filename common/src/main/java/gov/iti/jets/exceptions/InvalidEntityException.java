package gov.iti.jets.exceptions;

import java.io.Serializable;

public class InvalidEntityException extends RuntimeException implements Serializable {
    public InvalidEntityException(String message) {
        super(message);
    }
}
