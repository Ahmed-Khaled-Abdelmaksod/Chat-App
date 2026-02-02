package gov.iti.jets.entity;

import java.sql.Timestamp;

public class ContactMessage {
    private long id;
    private long contactChatId;
    private long senderId;
    private Long attachmentId;
    private String content;
    private Timestamp sentAt;
    private boolean isSeen;
    private Timestamp seenAt;

    public ContactMessage(){
        attachmentId = null;
    }

    public ContactMessage(long id, long contactChatId, long senderId, Long attachmentId, String content, Timestamp sentAt, boolean isSeen, Timestamp seenAt) {
        this.id = id;
        this.contactChatId = contactChatId;
        this.senderId = senderId;
        this.attachmentId = attachmentId;
        this.content = content;
        this.sentAt = sentAt;
        this.isSeen = isSeen;
        this.seenAt = seenAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getContactChatId() {
        return contactChatId;
    }

    public void setContactChatId(long contactChatId) {
        this.contactChatId = contactChatId;
    }

    public long getSenderId() {
        return senderId;
    }

    public void setSenderId(long senderId) {
        this.senderId = senderId;
    }

    public Long getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(Long attachmentId) {
        this.attachmentId = attachmentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Timestamp getSentAt() {
        return sentAt;
    }

    public void setSentAt(Timestamp sentAt) {
        this.sentAt = sentAt;
    }

    public boolean isSeen() {
        return isSeen;
    }

    public void setSeen(boolean seen) {
        isSeen = seen;
    }

    public Timestamp getSeenAt() {
        return seenAt;
    }

    public void setSeenAt(Timestamp seenAt) {
        this.seenAt = seenAt;
    }

    @Override
    public String toString() {
        return "ContactMessage{" +
                "id=" + id +
                ", contactChatId=" + contactChatId +
                ", senderId=" + senderId +
                ", attachmentId=" + attachmentId +
                ", content='" + content + '\'' +
                ", sentAt=" + sentAt +
                ", isSeen=" + isSeen +
                ", seenAt=" + seenAt +
                '}';
    }
}
