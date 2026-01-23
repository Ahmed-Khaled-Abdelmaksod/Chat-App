package gov.iti.jets.dao;

import gov.iti.jets.entity.Announcement;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface AnnouncementDao {
    public Long create(Announcement announcement);
    public Optional<Announcement> findById(Long id);
    public List<Announcement> findAll();
    public List<Announcement> findByAdminId(Long adminId);
    public boolean update(Announcement announcement);
    public boolean delete(Long id);

}
