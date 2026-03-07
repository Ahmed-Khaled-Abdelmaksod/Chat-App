package gov.iti.jets.model;

import gov.iti.jets.dto.ChatDto;
import gov.iti.jets.dto.UserDto;
import java.io.File;
import java.time.LocalDate;

/**
 * Singleton class representing the current user's session.
 * Holds user data after successful login.
 */
public class UserSession {

    private static UserSession instance;

    private Long userId;
    private String phoneNumber;
    private String displayName;
    private String email;
    private String bio;
    private String gender;
    private String country;
    private LocalDate dateOfBirth;
    private File profilePicture;
    // Status refactored to Property for real-time UI updates
    private final javafx.beans.property.StringProperty status = new javafx.beans.property.SimpleStringProperty();
    private String profilePictureUrl;
    private ChatDto pendingChatToOpen; // Used to pass chat between views
    private Long currentOpenedChat;



    private UserSession() {
    }
    public static synchronized UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void setAll(UserDto userDto){
        setUserId(userDto.getId());
        setPhoneNumber(userDto.getPhoneNumber());
        setDisplayName(userDto.getFirstName() + " " + userDto.getLastName());
        setEmail(userDto.getEmail());
        setBio(userDto.getBio());
        setGender(userDto.getGender());
        setCountry(userDto.getCountry());
        setDateOfBirth(userDto.getDateOfBirth());
        setStatus(userDto.getStatus().toString());
    }

    public void setAll(UserDto userDto, File picture){
        setAll(userDto);
        setProfilePicture(picture);
        if(picture != null) setProfilePictureUrl(picture.getAbsolutePath());
    }

    public void setProfilePictureUrl(String url){
        if(url == null || url.isBlank()) return;
        profilePictureUrl = url;
    }
    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void clear() {
        userId = null;
        phoneNumber = null;
        displayName = null;
        email = null;
        bio = null;
        gender = null;
        country = null;
        dateOfBirth = null;
        profilePicture = null;
        status.set(null); // Property wrapper reset
        pendingChatToOpen = null;
        profilePictureUrl = null;
    }

    public boolean isLoggedIn() {
        return userId != null && phoneNumber != null && !phoneNumber.isEmpty();
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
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

    public File getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(File profilePicture) {
        if(profilePicture == null) return;
        this.profilePicture = profilePicture;
    }

    public String getStatus() {
        return status.get();
    }

    public void setStatus(String status) {
        this.status.set(status);
    }

    public javafx.beans.property.StringProperty statusProperty() {
        return status;
    }

    public ChatDto getPendingChatToOpen() {
        return pendingChatToOpen;
    }

    public void setPendingChatToOpen(ChatDto chat) {
        this.pendingChatToOpen = chat;
    }

    public ChatDto consumePendingChat() {
        ChatDto chat = pendingChatToOpen;
        pendingChatToOpen = null;
        return chat;
    }
    public Long getCurrentOpenedChat() {
        return currentOpenedChat;
    }

    public void setCurrentOpenedChat(Long currentOpenedChat) {
        this.currentOpenedChat = currentOpenedChat;
    }
}
