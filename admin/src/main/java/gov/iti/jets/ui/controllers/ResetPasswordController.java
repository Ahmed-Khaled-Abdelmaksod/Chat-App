package gov.iti.jets.ui.controllers;

import gov.iti.jets.interfaces.admin.AdminAuthServiceInt;
import gov.iti.jets.rmiservices.AdminAuthServiceGetter;
import gov.iti.jets.ui.helpers.AdminSession;
import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import gov.iti.jets.ui.mappers.AdminSessionMapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;
import javafx.scene.control.PasswordField;

import java.rmi.RemoteException;

public class ResetPasswordController {

    @FXML
    private PasswordField newPasswordField;
    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private void handleSubmit(ActionEvent event) {
        String newPass = newPasswordField.getText();
        String confirmPass = confirmPasswordField.getText();

        if (newPass.isEmpty() || confirmPass.isEmpty()) {
            showAlert("Error", "Please enter both fields.");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            showAlert("Error", "Passwords do not match.");
            return;
        }
        if(validate(newPass)) {
            System.out.println("Updating password to: " + newPass);
            AdminAuthServiceInt adminAuthService = AdminAuthServiceGetter.getAdminAuthService();
            try {
                boolean updateStatus = adminAuthService.updatePassword(AdminSessionMapper.toAdminDto(AdminSession.getInstance()),newPass);
                if(updateStatus) {
                    showAlert("Success", "Password updated successfully. You can try the new password");
                    ServerStageCoordinator.getInstance().switchToLogin();
                }else {
                    showAlert("Failed", "try later :).");
                    ServerStageCoordinator.getInstance().switchToLogin();
                }
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }

    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        if (title.equals("Error")) {
            alert.setAlertType(Alert.AlertType.ERROR);
        }
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private boolean validate(String password) {

        // 2. Password Validation: Check for Complexity
        if (password.isEmpty()) {
            showAlert("Input Error", "Password cannot be empty.");
            return false;
        }

        // Must have 1 Uppercase, 1 Number, and min 8 characters
        String passwordRegex = "^(?=.*[A-Z])(?=.*\\d).{8,}$";
        if (!password.matches(passwordRegex)) {
            showAlert("Security Restriction",
                    "Password must contain:\n" +
                            "- At least 8 characters\n" +
                            "- At least one uppercase letter\n" +
                            "- At least one numeric digit");
            return false;
        }
        return true;
    }

}

