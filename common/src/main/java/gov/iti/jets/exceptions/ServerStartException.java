package gov.iti.jets.exceptions;

import java.io.Serializable;

public class ServerStartException extends Exception implements Serializable {
    public ServerStartException(String message) {
        super(message);
    }
}
