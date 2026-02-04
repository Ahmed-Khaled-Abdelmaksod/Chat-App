package gov.iti.jets.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public class InvitationDto implements Serializable {
    private Long id;
    private Long senderId;
    private String senderName;
    private String phoneNumber;
    private String recipentEmail;


    public String getRecipentEmail() {
        return recipentEmail;
    }

    public void setRecipentEmail(String recipentEmail) {
        this.recipentEmail = recipentEmail;
    }


    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    private String receiverName;
    LocalDateTime createdAt;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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
