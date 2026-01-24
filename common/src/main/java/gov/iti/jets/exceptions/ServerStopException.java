package gov.iti.jets.exceptions;

import java.io.Serializable;

public class ServerStopException extends Exception implements Serializable {
    public ServerStopException(String message) {
        super(message);
    }
}
