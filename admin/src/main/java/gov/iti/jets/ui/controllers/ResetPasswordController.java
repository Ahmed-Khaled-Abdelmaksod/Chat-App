package gov.iti.jets.ui.controllers;

import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;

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

        // Mock update password logic
        System.out.println("Updating password to: " + newPass);

        showAlert("Success", "Password updated successfully.");

        ServerStageCoordinator.getInstance().switchToDashboard();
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
}

