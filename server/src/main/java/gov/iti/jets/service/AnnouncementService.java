package gov.iti.jets.service;

import gov.iti.jets.dao.AnnouncementDaoImpl;
import gov.iti.jets.entity.Announcement;
import gov.iti.jets.exceptions.EntityNotFoundException;
import gov.iti.jets.exceptions.InvalidEntityException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class AnnouncementService {

    private final AnnouncementDaoImpl dao;

    private static final AnnouncementService instance =
            new AnnouncementService(AnnouncementDaoImpl.getInstance());

    public static AnnouncementService getInstance() {
        return instance;
    }

    private AnnouncementService(AnnouncementDaoImpl dao) {
        this.dao = dao;
    }

    // ---------------- CREATE ----------------

    
    public Long create(Announcement announcement) {
        validate(announcement);

        // Business rule: default send time = now
        if (announcement.getSendAt() == null) {
            announcement.setSendAt(LocalDateTime.now());
        }

        return dao.create(announcement);
    }

    // ---------------- READ ----------------

    
    public Announcement findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Announcement id cannot be null");
        }

        return dao.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Announcement with id " + id + " not found"));
    }

    
    public List<Announcement> findAll() {
        return dao.findAll();
    }

    
    public List<Announcement> findByAdminId(Long adminId) {
        if (adminId == null) {
            throw new IllegalArgumentException("Admin id cannot be null");
        }
        return dao.findByAdminId(adminId);
    }

    // ---------------- UPDATE ----------------

    
    public void update(Announcement announcement) {
        if (announcement == null || announcement.getId() == null) {
            throw new InvalidEntityException("Announcement and id must not be null");
        }

        validate(announcement);

        boolean updated = dao.update(announcement);
        if (!updated) {
            throw new EntityNotFoundException(
                    "Announcement with id " + announcement.getId() + " not found");
        }
    }

    // ---------------- DELETE ----------------

    
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Announcement id cannot be null");
        }

        boolean deleted = dao.delete(id);
        if (!deleted) {
            throw new EntityNotFoundException(
                    "Announcement with id " + id + " not found");
        }
    }

    // ---------------- VALIDATION ----------------

    private void validate(Announcement a) {
        Objects.requireNonNull(a, "Announcement cannot be null");

        if (a.getAdminId() == null) {
            throw new InvalidEntityException("Admin id is required");
        }

        if (isBlank(a.getTitle())) {
            throw new InvalidEntityException("Title is required");
        }

        if (isBlank(a.getContent())) {
            throw new InvalidEntityException("Content is required");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
