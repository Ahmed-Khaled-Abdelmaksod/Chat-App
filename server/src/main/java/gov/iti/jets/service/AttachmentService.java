package gov.iti.jets.service;

import gov.iti.jets.dao.AttachmentDao;
import gov.iti.jets.dao.AttachmentDaoImpl;
import gov.iti.jets.entity.Attachment;
import gov.iti.jets.exceptions.AttachmentNotFoundException;
import java.sql.SQLException;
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
}
