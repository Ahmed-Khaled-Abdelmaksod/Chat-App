package gov.iti.jets.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GroupMessageDto extends BaseMessageDto{

    private long groupChatId;
    private List<String> receiverPhone = new ArrayList<>();
    AttachmentDto attachmentDto ;
    public GroupMessageDto(){
    }
    public void setAttachmentDto(AttachmentDto attachmentDto){
        this.attachmentDto = attachmentDto;
    }
    public AttachmentDto getAttachmentDto(){
        return attachmentDto;
    }


    public GroupMessageDto(long groupChatId, List<String> receiverPhone) {
        this.groupChatId = groupChatId;
        this.receiverPhone = receiverPhone;
    }

    public GroupMessageDto(Long senderId, String senderPhone, String content, LocalDateTime sentAt, long groupChatId, List<String> receiverPhone) {
        super(senderId, senderPhone, content, sentAt);
        this.groupChatId = groupChatId;
        this.receiverPhone = receiverPhone;
    }

    public long getGroupChatId() {
        return groupChatId;
    }

    public void setGroupChatId(long groupChatId) {
        this.groupChatId = groupChatId;
    }

    public List<String> getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(List<String> receiverPhone) {
        this.receiverPhone = receiverPhone;
    }
}
