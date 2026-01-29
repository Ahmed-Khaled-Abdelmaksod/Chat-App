package gov.iti.jets.ui.helpers;
public class AdminSession {
    private static AdminSession instance;

    private String userId;
    private String phoneNumber;
    private String firstName;
    private String lastName;
    private String role; // "Admin" or "Super Admin"

    private AdminSession() {
    }

    public static AdminSession getInstance() {
        if (instance == null) {
            instance = new AdminSession();
        }
        return instance;
    }

    public void login(String userId, String phoneNumber, String firstName, String lastName, String role) {
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    public void logout() {
        this.userId = null;
        this.phoneNumber = null;
        this.firstName = null;
        this.lastName = null;
        this.role = null;
    }

    public boolean isLoggedIn() {
        return userId != null;
    }

    public boolean isSuperAdmin() {
        return "Super Admin".equalsIgnoreCase(role);
    }

    public String getUserId() {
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

    public String getRole() {
        return role;
    }
}
