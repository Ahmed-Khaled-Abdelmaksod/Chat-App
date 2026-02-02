package gov.iti.jets.entity;

import gov.iti.jets.enums.InvitationStatus;

import java.sql.Timestamp;

public class GroupInvitation {
    private Long id;
    private Long inviterId;
    private Long inviteeId;
    private Long targetGroupId;
    private InvitationStatus status;
    private Timestamp createdAt;
    private Timestamp respondedAt;

    public GroupInvitation() {
        this.id = -1L;
        this.inviterId = -1L;
        this.inviteeId = -1L;
        this.targetGroupId = -1L;
        this.status = InvitationStatus.PENDING;
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.respondedAt = null;
    }

    public GroupInvitation(Long id, Long inviterId, Long inviteeId, Long targetGroupId, InvitationStatus status,
            Timestamp createdAt, Timestamp respondedAt) {
        this.id = id;
        this.inviterId = inviterId;
        this.inviteeId = inviteeId;
        this.targetGroupId = targetGroupId;
        this.status = status;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getInviterId() {
        return inviterId;
    }

    public void setInviterId(Long inviterId) {
        this.inviterId = inviterId;
    }

    public Long getInviteeId() {
        return inviteeId;
    }

    public void setInviteeId(Long inviteeId) {
        this.inviteeId = inviteeId;
    }

    public Long getTargetGroupId() {
        return targetGroupId;
    }

    public void setTargetGroupId(Long targetGroupId) {
        this.targetGroupId = targetGroupId;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    public void setStatus(InvitationStatus status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(Timestamp respondedAt) {
        this.respondedAt = respondedAt;
    }

    @Override
    public String toString() {
        return "GroupInvitation{" +
                "id=" + id +
                ", inviterId=" + inviterId +
                ", inviteeId=" + inviteeId +
                ", targetGroupId=" + targetGroupId +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", respondedAt=" + respondedAt +
                '}';
    }
}
