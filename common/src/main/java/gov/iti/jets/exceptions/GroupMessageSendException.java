package gov.iti.jets.exceptions;

import java.io.Serializable;

public class GroupMessageSendException extends RuntimeException implements Serializable {
    public GroupMessageSendException(String message) {
        super(message);
    }

    public GroupMessageSendException(String message, Throwable cause) {
        super(message, cause);
    }
}
