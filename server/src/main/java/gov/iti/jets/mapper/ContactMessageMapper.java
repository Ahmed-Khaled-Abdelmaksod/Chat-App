package gov.iti.jets.mapper;

import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.entity.ContactMessage;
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