package gov.iti.jets.dao;


import gov.iti.jets.entity.Attachment;

import java.sql.SQLException;
import java.util.Optional;

public interface AttachmentDao {
    Optional<Attachment> findById(long attachmentId) throws SQLException;
    Optional<Attachment> save(Attachment attachment) throws SQLException;
}
