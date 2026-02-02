package gov.iti.jets.service;

import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.dao.AttachmentDao;
import gov.iti.jets.dao.AttachmentDaoImpl;
import gov.iti.jets.dto.AttachmentDto;
import gov.iti.jets.entity.Attachment;
import gov.iti.jets.exceptions.AttachmentNotFoundException;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class AttachmentService {
    private final static AttachmentService instance;
    static{
        instance = new AttachmentService(AttachmentDaoImpl.getInstance());
    }
    public static AttachmentService getInstance(){
        return instance;
    }
    private final AttachmentDao attachmentDao;
    public AttachmentService(AttachmentDao attachmentDao){
        this.attachmentDao = attachmentDao;
    }
    public Attachment findById(long attachmentId){
        try{
            Optional<Attachment> attachment = attachmentDao.findById(attachmentId);
            if(attachment.isPresent())
                return attachment.get();
            else{
                throw new AttachmentNotFoundException("Attachment with Id " + attachmentId + "is not found");
            }
        }
        catch(SQLException e){

        }
        return null;
    }
    public Optional<Attachment> save(AttachmentDto attachmentDto){
        if(attachmentDto == null) return Optional.empty();

        byte[] bytesArr = attachmentDto.getBytesArr();
        if(bytesArr == null || bytesArr.length <= 0)
            return Optional.empty();

        try {
            String url = FileUtil.saveFile(bytesArr, attachmentDto.getSenderId() + "\\Attachments", attachmentDto.getFileName());
            try{
                Attachment attachment = new Attachment(
                        attachmentDto.getSenderId(),
                        url,
                        attachmentDto.getMimeType(),
                        attachmentDto.getFileName(),
                        ((long) bytesArr.length),
                        Timestamp.valueOf(LocalDateTime.now())
                );
                return AttachmentDaoImpl.getInstance().save(attachment);
            }
            catch (SQLException e){
                System.err.println("Error in database in saving attachment file: " + attachmentDto.getFileName());
                e.printStackTrace();
            }
        } catch (IOException e) {
            System.err.println("IOException while saving attachment file: " + attachmentDto.getFileName());
            e.printStackTrace();
        }

        return Optional.empty();
    }
}
