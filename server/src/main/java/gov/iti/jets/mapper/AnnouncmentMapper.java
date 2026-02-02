package gov.iti.jets.mapper;

import gov.iti.jets.dto.AnnouncementDto;
import gov.iti.jets.entity.Announcement;

public class AnnouncmentMapper {
    static public Announcement toEntity(AnnouncementDto announcementDto) {
        Announcement announcement = new Announcement();
        announcement.setId(announcementDto.getAnnouncementId());
        announcement.setAdminId(announcementDto.getAdminId());
        announcement.setContent(announcementDto.getContent());
        announcement.setTitle(announcementDto.getTitle());
        announcement.setSendAt(announcementDto.getSentAt());
        return announcement;
    }
    static public AnnouncementDto toDto(Announcement announcement) {
        AnnouncementDto announcementDto = new AnnouncementDto();
        announcementDto.setAnnouncementId(announcement.getId());
        announcementDto.setAdminId(announcement.getAdminId());
        announcementDto.setContent(announcement.getContent());
        announcementDto.setTitle(announcement.getTitle());
        announcementDto.setSentAt(announcement.getSendAt());
        return announcementDto;
    }
}
