package gov.iti.jets.dto;

import java.io.Serializable;

public class InvitationDto implements Serializable {
    private Long id;
    private Long senderId;
    private String phoneNumber;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return "InvitationDto{" +
                "id=" + id +
                ", senderId=" + senderId +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}
