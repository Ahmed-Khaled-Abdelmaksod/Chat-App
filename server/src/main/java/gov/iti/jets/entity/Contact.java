package gov.iti.jets.entity;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class Contact {
    long ownerId;
    long contactId;
    String category;
    Timestamp createdAt;

    public Contact(){

    }
    public Contact(long ownerId, long contactId, String category) {
        this.ownerId = ownerId;
        this.contactId = contactId;
        this.category = category;
        createdAt = Timestamp.valueOf(LocalDateTime.now());
    }

    public long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(long ownerId) {
        this.ownerId = ownerId;
    }

    public long getContactId() {
        return contactId;
    }

    public void setContactId(long contactId) {
        this.contactId = contactId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Contact{" +
                "ownerId=" + ownerId +
                ", contactId=" + contactId +
                ", category='" + category + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
