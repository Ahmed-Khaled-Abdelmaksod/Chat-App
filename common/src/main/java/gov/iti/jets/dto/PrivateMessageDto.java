package gov.iti.jets.dto;

public class PrivateMessageDto extends BaseMessageDto {
    private Long messageId;
    private Long chatId;
    private String reciverPhone;
    private byte[] attachment;

    public void setAttachment(byte[] attachment){
        this.attachment = attachment;
    }

    public byte[] getAttachment(){
        return attachment;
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
