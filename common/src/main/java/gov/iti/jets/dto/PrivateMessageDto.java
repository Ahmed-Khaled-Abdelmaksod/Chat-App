package gov.iti.jets.dto;

public class PrivateMessageDto extends BaseMessageDto {
    private Long messageId;
    private Long chatId;
    private String reciverPhone;
    AttachmentDto attachmentDto ;
    public PrivateMessageDto(){
        attachmentDto = null;
    }

    public void setAttachmentDto(AttachmentDto attachmentDto){
        this.attachmentDto = attachmentDto;
    }
    public AttachmentDto getAttachmentDto(){
        return attachmentDto;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public String getReciverPhone() {
        return reciverPhone;
    }

    public void setReciverPhone(String reciverPhone) {
        this.reciverPhone = reciverPhone;
    }

    @Override
    public String toString() {
        return "PrivateDto{" +
                "messageId=" + messageId +
                ", chatId=" + chatId +
                ", reciverPhone='" + reciverPhone + '\'' +
                ", sentAt=" + sentAt +
                ", content='" + content + '\'' +
                ", senderPhone='" + senderPhone + '\'' +
                ", senderId=" + senderId +
                '}';
    }
}
