package gov.iti.jets.dto;

import gov.iti.jets.enums.LoginStatus;

import java.io.Serializable;

public class AdminLoginResultDto implements Serializable {
    private AdminDto adminDto;
    private LoginStatus loginStatus;
    private boolean isFirstLogin;

    public AdminLoginResultDto(AdminDto adminDto, LoginStatus loginStatus, boolean isFirstLogin) {
        this.adminDto = adminDto;
        this.loginStatus = loginStatus;
        this.isFirstLogin = isFirstLogin;
    }

    public AdminLoginResultDto() {
        isFirstLogin = false;
    }
    public AdminDto getAdminDto() {
        return adminDto;
    }

    public boolean isFirstLogin() {
        return isFirstLogin;
    }

    public void setFirstLogin(boolean firstLogin) {
        isFirstLogin = firstLogin;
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
