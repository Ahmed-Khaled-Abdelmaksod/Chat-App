package gov.iti.jets.ui.controllers;


import gov.iti.jets.dto.AdminDto;
import gov.iti.jets.dto.AdminLoginResultDto;
import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.enums.LoginStatus;
import gov.iti.jets.interfaces.admin.AdminAuthServiceInt;
import gov.iti.jets.rmiservices.AdminAuthServiceGetter;
import gov.iti.jets.ui.helpers.AdminSession;
import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import gov.iti.jets.ui.mappers.AdminSessionMapper;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.rmi.RemoteException;

public class LoginController {

    @FXML
    private TextField phoneField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginBtn;
    private final AdminAuthServiceInt adminAuthService = AdminAuthServiceGetter.getAdminAuthService();

    @FXML
    private void handleLogin(ActionEvent event) {
        String phone = phoneField.getText();
        String password = passwordField.getText();


        if (!validateInputs()) return;

        LoginDto loginDto = new LoginDto(phone, password);
        loginBtn.setDisable(true);

        Task<AdminLoginResultDto> loginTask = new Task<>() {
            @Override
            protected AdminLoginResultDto call() throws RemoteException {

                return adminAuthService.login(loginDto);
            }
        };

        loginTask.setOnSucceeded(e -> {
            loginBtn.setDisable(false);
            AdminLoginResultDto result = loginTask.getValue();

            if (result.getLoginStatus() == LoginStatus.ACCESSGRANT) {
                AdminSessionMapper.setAdminSessionData(result.getAdminDto());

                if (result.isFirstLogin()) {
                    ServerStageCoordinator.getInstance().switchToResetPassword();
                } else {
                    ServerStageCoordinator.getInstance().switchToDashboard();
                }
            } else {
                showError("Invalid phone number or password.");
            }
        });


        loginTask.setOnFailed(e -> {
            loginBtn.setDisable(false);
            Throwable exception = loginTask.getException();
            exception.printStackTrace();
            showError("Server Connection Error: Unable to reach the login service.");
        });

        Thread thread = new Thread(loginTask);
        thread.setDaemon(true);
        thread.start();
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

}

