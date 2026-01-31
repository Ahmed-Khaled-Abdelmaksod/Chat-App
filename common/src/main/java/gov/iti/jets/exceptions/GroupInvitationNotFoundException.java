package gov.iti.jets.exceptions;

import java.io.Serializable;

public class GroupInvitationNotFoundException extends RuntimeException implements Serializable {
    public GroupInvitationNotFoundException(String message) {
        super(message);
    }
}
