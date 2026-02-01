package gov.iti.jets.ui.mappers;

import gov.iti.jets.dto.AdminDto;
import gov.iti.jets.ui.helpers.AdminSession;

public class AdminSessionMapper {
    static public AdminDto toAdminDto(AdminSession adminSession) {
        AdminDto adminDto = new AdminDto();

        adminDto.setLastName(adminSession.getLastName());
        adminDto.setAdminId(adminSession.getUserId());
        adminDto.setFirstName(adminSession.getFirstName());

        adminDto.setPhoneNumber(adminSession.getPhoneNumber());
        adminDto.setRole(adminSession.getRole());
        adminDto.setPicture(adminSession.getPicture());

        adminDto.setEmail(adminSession.getEmail());
        return adminDto;
    }
    static public void setAdminSessionData(AdminDto adminDto) {
        AdminSession adminSession = AdminSession.getInstance();
        adminSession.setRole(adminDto.getRole());
        adminSession.setFirstName(adminDto.getFirstName());
        adminSession.setLastName(adminDto.getLastName());

        adminSession.setPhoneNumber(adminDto.getPhoneNumber());
        adminSession.setUserId(adminDto.getAdminId());
        adminSession.setEmail(adminDto.getEmail());
        adminSession.setPicture(adminDto.getPicture());

    }
}
