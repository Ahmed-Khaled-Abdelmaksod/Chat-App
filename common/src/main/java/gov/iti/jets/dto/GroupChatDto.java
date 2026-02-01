package gov.iti.jets.dto;

import java.io.Serializable;
import java.util.List;

public class GroupChatDto implements Serializable {
    private String name;
    private String description;
    private Long createdBy;
    private List<Long> particpants;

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

    public List<Long> getParticpants() {
        return particpants;
    }

    public void setParticpants(List<Long> particpants) {
        this.particpants = particpants;
    }
}
