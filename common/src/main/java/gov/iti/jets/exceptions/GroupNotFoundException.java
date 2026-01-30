package gov.iti.jets.exceptions;

import java.io.Serializable;

public class GroupNotFoundException extends RuntimeException implements Serializable {
    public GroupNotFoundException(String message) {
        super(message);
    }
}
