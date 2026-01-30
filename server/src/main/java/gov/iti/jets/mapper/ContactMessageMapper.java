package gov.iti.jets.mapper;

import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.entity.GroupMessage;

import java.sql.Timestamp;

public class ContactMessageMapper {

    /**
     * Converts DTO (from Network/UI) to Entity (for Database)
     */
    public static ContactMessage toEntity(PrivateMessageDto dto) {
        if (dto == null) return null;

        ContactMessage entity = new ContactMessage();

        // Map common fields
        entity.setContactChatId(dto.getChatId());
        entity.setSenderId(dto.getSenderId());
        entity.setContent(dto.getContent());

        // Convert LocalDateTime/sentAt to SQL Timestamp
        if (dto.getSentAt() != null) {
            entity.setSentAt(Timestamp.valueOf(dto.getSentAt()));
        } else {
            entity.setSentAt(new Timestamp(System.currentTimeMillis()));
        }

        // attachmentId handling (if your DTO later includes it)
        //TODO
        entity.setAttachmentId(null);
        entity.setSeen(false); // Default for new messages

        return entity;
    }
    public static GroupMessage toEntity(GroupMessageDto dto) {
        if (dto == null) return null;

        GroupMessage groupMessage = new GroupMessage();

        // Map common fields
        groupMessage.setGroupId(dto.getGroupChatId());
        groupMessage.setSenderId(dto.getSenderId());
        groupMessage.setContent(dto.getContent());

        // Convert LocalDateTime/sentAt to SQL Timestamp
        if (dto.getSentAt() != null) {
            groupMessage.setSentAt(Timestamp.valueOf(dto.getSentAt()));
        } else {
            groupMessage.setSentAt(new Timestamp(System.currentTimeMillis()));
        }

        //handle attachment,seen

        return groupMessage;
    }

    /**
     * Converts Entity (from Database) to DTO (for Network/UI)
     */
    public static PrivateMessageDto toDto(ContactMessage entity, String senderPhone, String receiverPhone) {
        if (entity == null) return null;

        PrivateMessageDto dto = new PrivateMessageDto();

        dto.setChatId(entity.getContactChatId());
        dto.setSenderId(entity.getSenderId());
        dto.setContent(entity.getContent());

        // Convert SQL Timestamp back to LocalDateTime
        if (entity.getSentAt() != null) {
            dto.setSentAt(entity.getSentAt().toLocalDateTime());
        }

        // These fields come from your RMI Session or User Lookups
        dto.setSenderPhone(senderPhone);
        dto.setReciverPhone(receiverPhone);

        return dto;
    }
}