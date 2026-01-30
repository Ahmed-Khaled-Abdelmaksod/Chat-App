package gov.iti.jets.exceptions;

import java.io.Serializable;

public class GroupMessageNotFoundException extends RuntimeException implements Serializable {
    public GroupMessageNotFoundException(String message) {
        super(message);
    }

}
