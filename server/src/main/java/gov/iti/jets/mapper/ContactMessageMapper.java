package gov.iti.jets.mapper;

import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.dao.AttachmentDaoImpl;
import gov.iti.jets.dto.AttachmentDto;
import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.entity.Attachment;
import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.entity.GroupMessage;
import gov.iti.jets.service.AttachmentService;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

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

        AttachmentDto attachmentDto = dto.getAttachmentDto();

        if(attachmentDto != null &&
                attachmentDto.getBytesArr() != null &&
                attachmentDto.getBytesArr().length > 0) {
            Optional<Attachment> attachment = AttachmentService.getInstance().save(attachmentDto);
            attachment.ifPresent(value -> entity.setAttachmentId(value.getId()));
        }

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

        AttachmentDto attachmentDto = dto.getAttachmentDto();

        if(attachmentDto != null &&
                attachmentDto.getBytesArr() != null &&
                attachmentDto.getBytesArr().length > 0) {
            Optional<Attachment> attachment = AttachmentService.getInstance().save(attachmentDto);
            attachment.ifPresent(value -> groupMessage.setResourceId(value.getId()));
        }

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

        if(entity.getAttachmentId() != null) {
            try {
                Optional<Attachment> optionalAttachment = AttachmentDaoImpl.getInstance()
                        .findById(entity.getAttachmentId());

                if(optionalAttachment.isPresent()) {
                    Attachment attachment = optionalAttachment.get();
                    byte[] bytesArr = FileUtil.loadFile(attachment.getFilePath()) ;

                    AttachmentDto attachmentDto = new AttachmentDto(
                            attachment.getId(),
                            attachment.getName(),
                            attachment.getMimeType(),
                            bytesArr
                    );

                    dto.setAttachmentDto(attachmentDto);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("SQLException in ContactMessageMapper.toDto method");
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("IOException in ContactMessageMapper.toDto method");
            }
        }
        return dto;
    }
}