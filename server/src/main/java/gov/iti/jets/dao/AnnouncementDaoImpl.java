package gov.iti.jets.dao;

import gov.iti.jets.entity.Announcement;
import gov.iti.jets.exception.DatabaseOperationException;
import gov.iti.jets.provider.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AnnouncementDaoImpl implements AnnouncementDao{
    private final DataSource dataSource;
    private static final AnnouncementDaoImpl instance =
            new AnnouncementDaoImpl(DataSourceProvider.getMysqlDataSource());

    public static AnnouncementDaoImpl getInstance() {
        return instance;
    }

    public AnnouncementDaoImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Long create(Announcement announcement) {

        String sql = "INSERT INTO announcements (admin_id, title, content, send_at) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setObject(1, announcement.getAdminId());
            stmt.setString(2, announcement.getTitle());
            stmt.setString(3, announcement.getContent());
            stmt.setObject(4, announcement.getSendAt());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        catch (SQLException e) {
            throw new DatabaseOperationException("Error creating Announcement! \n" + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public Optional<Announcement> findById(Long id) {

        String sql = "SELECT * FROM announcements WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAnnouncement(rs));
                }
            }
        }
        catch (SQLException e) {
            throw new DatabaseOperationException("Error finding announcement by ID!\n" + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Announcement> findAll() {
        String sql = "SELECT * FROM announcements ORDER BY send_at DESC";
        List<Announcement> announcements = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                announcements.add(mapResultSetToAnnouncement(rs));
            }
        }
        catch (SQLException e) {
            throw new DatabaseOperationException("Error finding all announcement!\n" + e.getMessage(), e);
        }
        return announcements;
    }

    @Override
    public List<Announcement> findByAdminId(Long adminId){
        String sql = "SELECT * FROM announcements WHERE admin_id = ? ORDER BY send_at DESC";
        List<Announcement> announcements = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, adminId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    announcements.add(mapResultSetToAnnouncement(rs));
                }
            }
        }
        catch (SQLException e) {
            throw new DatabaseOperationException("Error finding announcements by admin id!\n" + e.getMessage(), e);
        }
        return announcements;
    }

    @Override
    public boolean update(Announcement announcement) {
        String sql = "UPDATE announcements SET admin_id = ?, title = ?, content = ?, send_at = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, announcement.getAdminId());
            stmt.setString(2, announcement.getTitle());
            stmt.setString(3, announcement.getContent());
            stmt.setObject(4, announcement.getSendAt());
            stmt.setLong(5, announcement.getId());

            return stmt.executeUpdate() > 0;
        }
        catch (SQLException e) {
            throw new DatabaseOperationException("Error updating announcement!\n" + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long id){
        String sql = "DELETE FROM announcements WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
        catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting announcement!\n" + e.getMessage(), e);
        }
    }

    private Announcement mapResultSetToAnnouncement(ResultSet rs) throws SQLException {
        Announcement announcement = new Announcement();
        announcement.setId(rs.getLong("id"));

        Long adminId = rs.getObject("admin_id", Long.class);
        announcement.setAdminId(adminId);

        announcement.setTitle(rs.getString("title"));
        announcement.setContent(rs.getString("content"));

        Timestamp sendAtTimestamp = rs.getTimestamp("send_at");
        if (sendAtTimestamp != null) {
            announcement.setSendAt(sendAtTimestamp.toLocalDateTime());
        }

        return announcement;
    }

    public void deleteAll()
    {
        String sql = "DELETE FROM announcements WHERE id > 0";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();){
            int rowsAffected = stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error counting admins: " + e.getMessage(), e);
        }
    }
}