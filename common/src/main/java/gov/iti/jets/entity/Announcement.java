package gov.iti.jets.entity;

import java.time.LocalDateTime;

public class Announcement {
    private Long id;
    private Long adminId;
    private String title;
    private String content;
    private LocalDateTime sendAt;

    public Announcement() {
    }

    public Announcement(Long id, Long adminId, String title, String content, LocalDateTime sendAt) {
        this.id = id;
        this.adminId = adminId;
        this.title = title;
        this.content = content;
        this.sendAt = sendAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getSendAt() {
        return sendAt;
    }

    public void setSendAt(LocalDateTime sendAt) {
        this.sendAt = sendAt;
    }

    @Override
    public String toString() {
        return "Announcement{" +
                "id=" + id +
                ", adminId=" + adminId +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", sendAt=" + sendAt +
                '}';
    }
}