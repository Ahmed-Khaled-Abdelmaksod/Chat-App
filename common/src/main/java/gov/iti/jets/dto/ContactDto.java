package gov.iti.jets.dto;

import gov.iti.jets.enums.UserStatus;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class ContactDto implements Serializable{
    private long contactId;
    private String category;
    private String displayName;     // from users table
    private String email;           // optional
    private String picture;         // URL or base64 for profile pic
    private String phone;
    private Timestamp addedAt;      // when added as contact
    private UserStatus status;

    public ContactDto(){

    }

    public ContactDto(long contactId, String category, String displayName, String email, String picture, String phone, UserStatus status) {
        this.contactId = contactId;
        this.category = category;
        this.displayName = displayName;
        this.email = email;
        this.picture = picture;
        this.phone = phone;
        this.status = status;
        addedAt = Timestamp.valueOf(LocalDateTime.now());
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

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Timestamp getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(Timestamp addedAt) {
        this.addedAt = addedAt;
    }

    @Override
    public String toString() {
        return "ContactDto{" +
                "contactId=" + contactId +
                ", category='" + category + '\'' +
                ", displayName='" + displayName + '\'' +
                ", email='" + email + '\'' +
                ", picture='" + picture + '\'' +
                ", phone='" + phone + '\'' +
                ", addedAt=" + addedAt +
                '}';
    }
}
