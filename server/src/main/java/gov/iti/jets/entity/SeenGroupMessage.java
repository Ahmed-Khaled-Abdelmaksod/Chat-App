package gov.iti.jets.entity;

import java.io.Serializable;
import java.sql.Timestamp;

public class SeenGroupMessage implements Serializable {

    private long messageId;
    private long userId;
    private Timestamp seenAt;

    public SeenGroupMessage() {
    }

    public SeenGroupMessage(long messageId, long userId, Timestamp seenAt) {
        this.messageId = messageId;
        this.userId = userId;
        this.seenAt = seenAt;
    }

    public long getMessageId() {
        return messageId;
    }

    public void setMessageId(long messageId) {
        this.messageId = messageId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Timestamp getSeenAt() {
        return seenAt;
    }

    public void setSeenAt(Timestamp seenAt) {
        this.seenAt = seenAt;
    }

    @Override
    public String toString() {
        return "SeenGroupMessage{" +
                "messageId=" + messageId +
                ", userId=" + userId +
                ", seenAt=" + seenAt +
                '}';
    }
}
