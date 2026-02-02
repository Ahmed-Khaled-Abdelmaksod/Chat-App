package gov.iti.jets.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public abstract class BaseMessageDto implements Serializable {
    protected Long senderId;
    protected String senderPhone;
    protected String content;
    protected LocalDateTime sentAt;
    protected String senderName;
    AttachmentDto attachmentDto ;


    public void setAttachmentDto(AttachmentDto attachmentDto){
        this.attachmentDto = attachmentDto;
    }
    public AttachmentDto getAttachmentDto(){
        return attachmentDto;
    }
    public BaseMessageDto() {
        senderId = -1L;
        senderPhone = "";
        content = "";
        sentAt = null;
    }

    public BaseMessageDto(Long senderId, String senderPhone, String content, LocalDateTime sentAt) {

        this.senderId = senderId;
        this.senderPhone = senderPhone;
        this.content = content;
        this.sentAt = sentAt;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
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

    public abstract Long getChatId() ;

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    @Override
    public String toString() {
        return "BaseMessageDto{" +
                "senderId=" + senderId +
                ", senderPhone='" + senderPhone + '\'' +
                ", senderName='" + senderName + '\'' +
                ", content='" + content + '\'' +
                ", sentAt=" + sentAt +
                '}';
    }
}
