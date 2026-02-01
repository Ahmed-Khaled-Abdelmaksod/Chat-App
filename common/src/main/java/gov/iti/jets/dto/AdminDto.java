package gov.iti.jets.dto;

import gov.iti.jets.enums.AdminRole;
import gov.iti.jets.enums.AdminStatus;
import gov.iti.jets.enums.Gender;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

public class AdminDto implements Serializable {
    private long adminId;
    private String phoneNumber;
    private String firstName;
    private String lastName;
    private String email;
    private byte[] picture;
    private Gender gender;
    private String country;
    private LocalDate dateOfBirth;
    private AdminStatus status;
    private LocalDateTime createdAT;
    private AdminRole role;

    public AdminDto() {

    }
    public AdminDto(long adminId, String phoneNumber, String firstName, String lastName, String email, byte[] picture, Gender gender, String country, LocalDate dateOfBirth, AdminStatus status, LocalDateTime createdAT, AdminRole role) {
        this.adminId = adminId;
        this.phoneNumber = phoneNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.picture = picture;
        this.gender = gender;
        this.country = country;
        this.dateOfBirth = dateOfBirth;
        this.status = status;
        this.createdAT = createdAT;
        this.role = role;
    }

    public long getAdminId() {
        return adminId;
    }

    public void setAdminId(long adminId) {
        this.adminId = adminId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public byte[] getPicture() {
        return picture;
    }

    public void setPicture(byte[] picture) {
        this.picture = picture;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public AdminStatus getStatus() {
        return status;
    }

    public void setStatus(AdminStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAT() {
        return createdAT;
    }

    public void setCreatedAT(LocalDateTime createdAT) {
        this.createdAT = createdAT;
    }

    public AdminRole getRole() {
        return role;
    }

    public void setRole(AdminRole role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "AdminDto{" +
                "adminId=" + adminId +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", picture=" + Arrays.toString(picture) +
                ", gender=" + gender +
                ", country='" + country + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", status=" + status +
                ", createdAT=" + createdAT +
                ", role=" + role +
                '}';
    }
}
