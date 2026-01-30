package gov.iti.jets.ui.helpers;

import gov.iti.jets.enums.AdminRole;

public class AdminSession {
    private static AdminSession instance;

    private long userId;
    private String phoneNumber;
    private String firstName;
    private String lastName;
    private AdminRole role; // "Admin" or "Super Admin"

    private AdminSession() {
    }

    public static AdminSession getInstance() {
        if (instance == null) {
            instance = new AdminSession();
        }
        return instance;
    }

    public void login(long userId, String phoneNumber, String firstName, String lastName, AdminRole role) {
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    public void logout() {
        this.userId = -1;
        this.phoneNumber = null;
        this.firstName = null;
        this.lastName = null;
        this.role = null;
    }

    public boolean isLoggedIn() {
        return userId != -1;
    }

    public boolean isSuperAdmin() {
        return role == AdminRole.SUPERADMIN;
    }

    public long getUserId() {
        return userId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public AdminRole getRole() {
        return role;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setRole(AdminRole role) {
        this.role = role;
    }
}
