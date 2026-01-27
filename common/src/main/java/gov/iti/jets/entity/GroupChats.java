package gov.iti.jets.entity;

import java.sql.Timestamp;

public class GroupChats {
    private Long id;
    private String name;
    private String description;
    private Long createdBy;
    private Timestamp createdAt;
    public GroupChats() {
        id = -1L;
        name = "";
        description = "";
        createdBy = -1L;
        createdAt = new Timestamp(0);
    }
    public GroupChats(Timestamp createdAt, Long createdBy, String description, String name, Long id) {
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.description = description;
        this.name = name;
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "GroupChats{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", createdBy='" + createdBy + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
