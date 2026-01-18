package gov.iti.jets.exception;

public class GroupMessageSendException extends RuntimeException {
    public GroupMessageSendException(String message) {
        super(message);
    }

    public GroupMessageSendException(String message, Throwable cause) {
        super(message, cause);
    }
}
