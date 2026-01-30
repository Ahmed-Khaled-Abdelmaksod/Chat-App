package gov.iti.jets.dto;

import gov.iti.jets.enums.LoginStatus;

import java.io.Serializable;

public class AdminLoginResultDto implements Serializable {
    private AdminDto adminDto;
    private LoginStatus loginStatus;

    public AdminLoginResultDto() {

    }
    public AdminLoginResultDto(AdminDto adminDto, LoginStatus loginStatus) {
        this.adminDto = adminDto;
        this.loginStatus = loginStatus;
    }

    public AdminDto getAdminDto() {
        return adminDto;
    }

    public void setAdminDto(AdminDto adminDto) {
        this.adminDto = adminDto;
    }

    public LoginStatus getLoginStatus() {
        return loginStatus;
    }

    public void setLoginStatus(LoginStatus loginStatus) {
        this.loginStatus = loginStatus;
    }

    @Override
    public String toString() {
        return "AdminLoginResultDto{" +
                "adminDto=" + adminDto +
                ", loginStatus=" + loginStatus +
                '}';
    }
}
