package gov.iti.jets.entity;

import java.sql.Timestamp;

public class Attachment {
    private long id;
    private long ownerId;
    private String filePath;
    private String mimeType;
    private long sizeBytes;
    private Timestamp createdAt;

    public Attachment(){

    }

    public Attachment(long id, long ownerId, String filePath, String mimeType, long sizeBytes, Timestamp createdAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.filePath = filePath;
        this.mimeType = mimeType;
        this.sizeBytes = sizeBytes;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(long ownerId) {
        this.ownerId = ownerId;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Attachment{" +
                "id=" + id +
                ", ownerId=" + ownerId +
                ", filePath='" + filePath + '\'' +
                ", mimeType='" + mimeType + '\'' +
                ", sizeBytes=" + sizeBytes +
                ", createdAt=" + createdAt +
                '}';
    }
}
