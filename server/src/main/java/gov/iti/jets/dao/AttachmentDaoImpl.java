package gov.iti.jets.dao;

import gov.iti.jets.entity.Attachment;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
                created_at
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
                return Optional.of(attachment);
            }
        }
        return Optional.empty();
    }
}
