package gov.iti.jets.entity;

import java.io.Serializable;
import java.sql.Timestamp;

public class GroupMessage implements Serializable {

    private long id;
    private long groupId;
    private long senderId;
    private String content;
    private Long resourceId; // Nullable, using Long wrapper
    private Timestamp sentAt;

    public GroupMessage() {
    }

    public GroupMessage(long id, long groupId, long senderId, String content, Long resourceId, Timestamp sentAt) {
        this.id = id;
        this.groupId = groupId;
        this.senderId = senderId;
        this.content = content;
        this.resourceId = resourceId;
        this.sentAt = sentAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getGroupId() {
        return groupId;
    }

    public void setGroupId(long groupId) {
        this.groupId = groupId;
    }

    public long getSenderId() {
        return senderId;
    }

    public void setSenderId(long senderId) {
        this.senderId = senderId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }

    public Timestamp getSentAt() {
        return sentAt;
    }

    public void setSentAt(Timestamp sentAt) {
        this.sentAt = sentAt;
    }

    @Override
    public String toString() {
        return "GroupMessage{" +
                "id=" + id +
                ", groupId=" + groupId +
                ", senderId=" + senderId +
                ", content='" + content + '\'' +
                ", resourceId=" + resourceId +
                ", sentAt=" + sentAt +
                '}';
    }
}
