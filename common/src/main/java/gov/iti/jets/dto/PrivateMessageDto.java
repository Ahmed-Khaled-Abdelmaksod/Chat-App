package gov.iti.jets.dto;

public class PrivateMessageDto extends BaseMessageDto{
    private Long chatId;
    private String reciverPhone;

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
                "chatId=" + chatId +
                ", reciverPhone='" + reciverPhone + '\'' +
                ", sentAt=" + sentAt +
                ", content='" + content + '\'' +
                ", senderPhone='" + senderPhone + '\'' +
                ", senderId=" + senderId +
                '}';
    }
}
