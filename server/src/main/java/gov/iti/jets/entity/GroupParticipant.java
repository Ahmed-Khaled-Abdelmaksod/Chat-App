package gov.iti.jets.entity;

import java.sql.Timestamp;

public class GroupParticipant {

    private Long id;
    private Long groupId;
    private Long userId;
    private GroupParticipantRole role;
    private Timestamp joinedAt;

    public GroupParticipant() {
        id = -1L;
        groupId = -1L;
        userId = -1L;
        role = GroupParticipantRole.MEMBER;
        joinedAt = new Timestamp(0);
    }
    public GroupParticipant(Long id, Long groupId, Long userId, GroupParticipantRole role, Timestamp joinedAt) {
        this.id = id;
        this.groupId = groupId;
        this.userId = userId;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public GroupParticipantRole getRole() {
        return role;
    }

    public void setRole(GroupParticipantRole role) {
        this.role = role;
    }

    public Timestamp getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(Timestamp joinedAt) {
        this.joinedAt = joinedAt;
    }

    @Override
    public String toString() {
        return "GroupParticipant{" +
                "id=" + id +
                ", groupId=" + groupId +
                ", userId=" + userId +
                ", role=" + role +
                ", joinedAt=" + joinedAt +
                '}';
    }
}
