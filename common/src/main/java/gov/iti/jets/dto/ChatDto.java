package gov.iti.jets.dto;

import gov.iti.jets.enums.UserStatus;
import java.io.Serializable;
import java.sql.Timestamp;

public class ChatDto implements Serializable {
    private Long chatId;
    private String name;
    private String lastMessage;
    private Timestamp timestamp;
    private boolean isGroup;
    private String status;
    private UserStatus userStatus;
    private String receiverPhone;
    private byte[] profileImage;
    private String receiverBio;
    private String profileImageUrl;

    public void setProfileImage(byte[] profileImage){
        this.profileImage = profileImage;
    }
    public byte[] getProfileImage() {
        return profileImage;
    }

    public void setProfileImageUrl(String profileImageUrl){
        this.profileImageUrl = profileImageUrl;
    }
    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setReceiverBio(String bio){
        receiverBio = bio;
    }

    public String getReceiverBio(){
        return receiverBio;
    }

    public ChatDto() {
    }

    public ChatDto(Long chatId, String name, byte[] image, String lastMessage, Timestamp timestamp, boolean isGroup,
            String status, UserStatus userStatus) {
        this.chatId = chatId;
        this.name = name;
        this.profileImage = image;
        this.lastMessage = lastMessage;
        this.timestamp = timestamp;
        this.isGroup = isGroup;
        this.status = status;
        this.userStatus = userStatus;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public byte[] getImage() {
        return profileImage;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isGroup() {
        return isGroup;
    }

    public void setGroup(boolean group) {
        isGroup = group;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public UserStatus getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(UserStatus userStatus) {
        this.userStatus = userStatus;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    @Override
    public String toString() {
        return "ChatDto{" +
                "chatId=" + chatId +
                ", name='" + name + '\'' +
                ", lastMessage='" + lastMessage + '\'' +
                ", timestamp=" + timestamp +
                ", isGroup=" + isGroup +
                ", status='" + status + '\'' +
                ", userStatus=" + userStatus +
                '}';
    }
}
