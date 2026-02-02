package gov.iti.jets.entity;

import java.sql.Timestamp;

public class Attachment {
    private Long id;
    private Long ownerId;
    private String filePath;
    private String mimeType;
    private String name;
    private Long sizeBytes;
    private Timestamp createdAt;

    public Attachment(){

    }

    public Attachment(Long ownerId, String filePath, String mimeType, String name, Long sizeBytes, Timestamp createdAt) {
        this.ownerId = ownerId;
        this.filePath = filePath;
        this.mimeType = mimeType;
        this.name = name;
        this.sizeBytes = sizeBytes;
        this.createdAt = createdAt;
    }

    public void setName(String name){
        this.name = name;
    }
    public String getName(){
        return name;
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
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

    public Long getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(Long sizeBytes) {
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
