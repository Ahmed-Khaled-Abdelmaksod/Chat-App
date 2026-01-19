package gov.iti.jets.entity;

import java.sql.Timestamp;

public class ContactChat {
private long ContactChatId;
private long firstUserId;
private long secondUserId;
private Timestamp createdAt;

    public ContactChat(){

    }

    public ContactChat(long contactChatId, long firstUserId, long secondUserId, Timestamp createdAt) {
        ContactChatId = contactChatId;
        this.firstUserId = firstUserId;
        this.secondUserId = secondUserId;
        this.createdAt = createdAt;
    }

    public long getContactChatId() {
        return ContactChatId;
    }

    public void setContactChatId(long contactChatId) {
        ContactChatId = contactChatId;
    }

    public long getFirstUserId() {
        return firstUserId;
    }

    public void setFirstUserId(long firstUserId) {
        this.firstUserId = firstUserId;
    }

    public long getSecondUserId() {
        return secondUserId;
    }

    public void setSecondUserId(long secondUserId) {
        this.secondUserId = secondUserId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ContactChat{" +
                "ContactChatId=" + ContactChatId +
                ", firstUserId=" + firstUserId +
                ", secondUserId=" + secondUserId +
                ", createdAt=" + createdAt +
                '}';
    }
}

