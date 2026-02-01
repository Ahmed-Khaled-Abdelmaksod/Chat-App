package gov.iti.jets.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public class AnnouncementDto implements Serializable {
    private Long announcementId;
    private Long adminId;
    private String title;
    private String content;
    private LocalDateTime sentAt;

    public AnnouncementDto(LocalDateTime sentAt, String content, String title, Long adminId, Long announcementId) {
        this.sentAt = sentAt;
        this.content = content;
        this.title = title;
        this.adminId = adminId;
        this.announcementId = announcementId;
    }
    public AnnouncementDto() {

    }
    public Long getAnnouncementId() {
        return announcementId;
    }

    public void setAnnouncementId(Long announcementId) {
        this.announcementId = announcementId;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    @Override
    public String toString() {
        return "AnnouncementDto{" +
                "announcementId=" + announcementId +
                ", adminId=" + adminId +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", sentAt=" + sentAt +
                '}';
    }
}
