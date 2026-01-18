package gov.iti.jets.entity;

import java.io.Serializable;
import java.sql.Timestamp;

public class GroupMessage implements Serializable {

    private int id;
    private int groupId;
    private int senderId;
    private String content;
    private int resourceId;
    private Timestamp sentAt;

    public GroupMessage() {
    }

    public GroupMessage(int id, int groupId, int senderId, String content, int resourceId, Timestamp sentAt) {
        this.id = id;
        this.groupId = groupId;
        this.senderId = senderId;
        this.content = content;
        this.resourceId = resourceId;
        this.sentAt = sentAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getResourceId() {
        return resourceId;
    }

    public void setResourceId(int resourceId) {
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
