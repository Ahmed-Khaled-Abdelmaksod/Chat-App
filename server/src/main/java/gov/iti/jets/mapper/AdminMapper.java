package gov.iti.jets.mapper;

import gov.iti.jets.dto.AdminDto;
import gov.iti.jets.entity.Admin;
import gov.iti.jets.entity.Gender;
import gov.iti.jets.enums.AdminRole;
import gov.iti.jets.enums.AdminStatus;

import java.util.Arrays;

public class AdminMapper {
    static public Admin toEntity(AdminDto adminDto) {
        Admin admin = new Admin();

        admin.setCountry(adminDto.getCountry());
        admin.setCreatedAt(adminDto.getCreatedAT());
        admin.setEmail(adminDto.getEmail());

        admin.setId(adminDto.getAdminId());
        admin.setFirstName(adminDto.getFirstName());
        admin.setGender(Gender.valueOf(String.valueOf(adminDto.getGender())));

        admin.setPicture(Arrays.toString(adminDto.getPicture()));
        admin.setLastName(adminDto.getLastName());
        admin.setRole(adminDto.getRole().toString());

        admin.setDateOfBirth(adminDto.getDateOfBirth());
        admin.setPhoneNumber(adminDto.getPhoneNumber());
        admin.setStatus(adminDto.getStatus().toString());
        return admin;
    }
    static public AdminDto toAdminDto(Admin admin) {
        AdminDto adminDto = new AdminDto();

        adminDto.setAdminId(admin.getId());
        adminDto.setCountry(admin.getCountry());
        adminDto.setCreatedAT(admin.getCreatedAt());

        adminDto.setPicture(admin.getPicture().getBytes());
        adminDto.setStatus(AdminStatus.valueOf(admin.getStatus()));
        adminDto.setEmail(admin.getEmail());

        adminDto.setRole(AdminRole.valueOf(admin.getRole()));
        adminDto.setGender(gov.iti.jets.enums.Gender.valueOf(admin.getGender().toString()));
        adminDto.setPhoneNumber(admin.getPhoneNumber());

        adminDto.setDateOfBirth(admin.getDateOfBirth());
        adminDto.setFirstName(admin.getFirstName());
        adminDto.setLastName(admin.getLastName());
        return adminDto;
    }
}
