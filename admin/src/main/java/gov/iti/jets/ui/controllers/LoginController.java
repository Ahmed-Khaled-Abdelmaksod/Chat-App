package gov.iti.jets.ui.controllers;


import gov.iti.jets.dto.AdminDto;
import gov.iti.jets.dto.AdminLoginResultDto;
import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.enums.LoginStatus;
import gov.iti.jets.interfaces.admin.AdminAuthServiceInt;
import gov.iti.jets.rmiservices.AdminAuthServiceGetter;
import gov.iti.jets.ui.helpers.AdminSession;
import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.rmi.RemoteException;

public class LoginController {

    @FXML
    private TextField phoneField;
    @FXML
    private PasswordField passwordField;
    private final AdminAuthServiceInt adminAuthService = AdminAuthServiceGetter.getAdminAuthService();

    @FXML
    private void handleLogin(ActionEvent event) {

        String phone = phoneField.getText();
        String password = passwordField.getText();
        LoginDto loginDto = new LoginDto(phone,password);
        try {
            if (validateInputs()) {
                AdminLoginResultDto adminLoginResultDto = adminAuthService.login(loginDto);
                if (adminLoginResultDto.getLoginStatus() == LoginStatus.ACCESSGRANT) {
                    setAdminSessionData(adminLoginResultDto);
                    if(adminLoginResultDto.isFirstLogin()) {
                        ServerStageCoordinator.getInstance().switchToResetPassword();
                    }else {
                        ServerStageCoordinator.getInstance().switchToDashboard();
                    }
                } else if (adminLoginResultDto.getLoginStatus() == LoginStatus.USERNOTFOUND) {
                    showError("Admin not found");
                } else {
                    showError("Invalid phone number or password.");
                }
            }
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Failed");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    private boolean validateInputs() {
        String phone = phoneField.getText().trim();
        String password = passwordField.getText();

        // 1. Phone Validation: Check for characters and length
        if (phone.isEmpty()) {
            showErrorPopup("Input Error", "Phone number cannot be empty.");
            return false;
        }

        // Check if contains anything other than digits
        if (!phone.matches("\\d+")) {
            showErrorPopup("Validation Error", "Phone number must contain only digits (no characters or spaces).");
            return false;
        }

        if (phone.length() < 10 || phone.length() > 15) {
            showErrorPopup("Validation Error", "Phone number must be between 10 and 15 digits.");
            return false;
        }

        // 2. Password Validation: Check for Complexity
        if (password.isEmpty()) {
            showErrorPopup("Input Error", "Password cannot be empty.");
            return false;
        }

        // Must have 1 Uppercase, 1 Number, and min 8 characters
        String passwordRegex = "^(?=.*[A-Z])(?=.*\\d).{8,}$";
        if (!password.matches(passwordRegex)) {
            showErrorPopup("Security Restriction",
                    "Password must contain:\n" +
                            "- At least 8 characters\n" +
                            "- At least one uppercase letter\n" +
                            "- At least one numeric digit");
            return false;
        }

        return true;
    }
    private void showErrorPopup(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null); // Keeps it clean
        alert.setContentText(message);

        // Optional: Add your custom CSS to the popup
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        dialogPane.getStyleClass().add("my-dialog");

        alert.showAndWait(); // Pauses execution until admin clicks 'OK'
    }
    private void setAdminSessionData(AdminLoginResultDto adminLoginResultDto) {
        AdminSession adminSession = AdminSession.getInstance();
        adminSession.setRole(adminLoginResultDto.getAdminDto().getRole());
        adminSession.setFirstName(adminLoginResultDto.getAdminDto().getFirstName());
        adminSession.setLastName(adminLoginResultDto.getAdminDto().getLastName());
        adminSession.setPhoneNumber(adminLoginResultDto.getAdminDto().getPhoneNumber());
        adminSession.setUserId(adminLoginResultDto.getAdminDto().getAdminId());
    }
}

