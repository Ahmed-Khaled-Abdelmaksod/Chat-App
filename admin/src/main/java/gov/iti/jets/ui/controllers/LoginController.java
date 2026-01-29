package gov.iti.jets.ui.controllers;


import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField phoneField;
    @FXML
    private PasswordField passwordField;

    @FXML
    private void handleLogin(ActionEvent event) {
        String phone = phoneField.getText();
        String password = passwordField.getText();

        if (validate(phone, password)) {
            // Check if super admin (mock check)
            boolean isSuperAdmin = "admin".equals(password); // Simplified mock

            // Just for demo, we are setting a property on coordinator or controller?
            // Ideally we pass user session.
            // For now, let's just switch. Logic for super admin will be handled by passing
            // context later if needed
            // or we assume DashboardController fetches current user.

            // Since we need to know if it's super admin for the dashboard button:
            // Let's assume a static Session or similar.
            // For this iteration, I'll pass a rudimentary flag or just switch.

            // First time login check (if password is default "password123")
            if ("password123".equals(password)) {
                ServerStageCoordinator.getInstance().switchToResetPassword();
            } else {
                ServerStageCoordinator.getInstance().switchToDashboard();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login Failed");
            alert.setHeaderText(null);
            alert.setContentText("Invalid phone number or password.");
            alert.showAndWait();
        }
    }

    private boolean validate(String phone, String password) {
        // Mock validation
        return phone != null && !phone.isEmpty() && password != null && !password.isEmpty();
    }
}

