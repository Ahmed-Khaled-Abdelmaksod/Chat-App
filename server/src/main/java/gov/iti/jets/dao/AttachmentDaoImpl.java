package gov.iti.jets.dao;

import gov.iti.jets.entity.Attachment;
import gov.iti.jets.exceptions.DatabaseOperationException;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Optional;

public class AttachmentDaoImpl implements AttachmentDao{
    private static final AttachmentDaoImpl instance;
    static{
        instance = new AttachmentDaoImpl(DataSourceProvider.getMysqlDataSource());
    }
    public static AttachmentDao getInstance(){
        return instance;
    }
    private final DataSource dataSource;

    public AttachmentDaoImpl(DataSource dataSource){
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Attachment> findById(long attachmentId) throws SQLException {
        String sql = """
                SELECT id,
                owner_id,
                file_path,
                mime_type,
                size_bytes,
                created_at,
                name
                from attachments
                WHERE id=?
                """;
        try(Connection conn = dataSource.getConnection()){
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, attachmentId);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                Attachment attachment = new Attachment();
                attachment.setId(rs.getLong("id"));
                attachment.setOwnerId(rs.getLong("owner_id"));
                attachment.setFilePath(rs.getString("file_path"));
                attachment.setMimeType(rs.getString("mime_type"));
                attachment.setSizeBytes(rs.getLong("size_bytes"));
                attachment.setCreatedAt(rs.getTimestamp("created_at"));
                attachment.setName(rs.getString("name"));
                return Optional.of(attachment);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Attachment> save(Attachment attachment) throws SQLException {
        String sql = """
                INSERT INTO attachments (owner_id, file_path, mime_type, size_bytes, name)
                VALUES (?, ?, ?, ?, ?);
                """;
        try(Connection conn = dataSource.getConnection()){
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, attachment.getOwnerId());
            ps.setString(2, attachment.getFilePath());
            ps.setString(3, attachment.getMimeType());
            ps.setLong(4, attachment.getSizeBytes());
            ps.setString(5, attachment.getName());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DatabaseOperationException("Failed to insert Attachment");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    attachment.setId(keys.getLong(1));
                } else {
                    throw new DatabaseOperationException("Failed to retrieve generated attachment ID");
                }
            }
            catch (Exception e){
                throw new DatabaseOperationException("Failed to retrieve generated attachment ID");
            }
            return Optional.of(attachment);
        }
    }
}
