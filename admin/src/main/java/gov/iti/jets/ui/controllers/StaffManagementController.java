package gov.iti.jets.ui.controllers;


import gov.iti.jets.dto.AdminDto;
import gov.iti.jets.enums.AdminRegisterationStatus;
import gov.iti.jets.enums.AdminRole;
import gov.iti.jets.enums.AdminStatus;
import gov.iti.jets.enums.Gender;
import gov.iti.jets.interfaces.admin.AdminAuthServiceInt;
import gov.iti.jets.rmiservices.AdminAuthServiceGetter;
import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

public class StaffManagementController implements Initializable {

    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField emailField;
    @FXML
    private DatePicker dobPicker;
    @FXML
    private TextField countryField;
    @FXML
    private ComboBox<String> genderCombo;
    @FXML
    private ComboBox<String> roleCombo;

    @FXML
    private Button createBtn;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        genderCombo.setItems(FXCollections.observableArrayList("Male", "Female"));
        roleCombo.setItems(FXCollections.observableArrayList("Admin", "SuperAdmin"));
    }

    @FXML
    private void handleCreate(ActionEvent event) {
        // Basic validation
        if (firstNameField.getText().isEmpty() || emailField.getText().isEmpty() ||
                roleCombo.getValue() == null) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validation Error");
            alert.setHeaderText(null);
            alert.setContentText("Please fill in all required fields.");
            alert.showAndWait();
            return;
        }
        // communicate with backend
        AdminAuthServiceInt adminAuthService = AdminAuthServiceGetter.getAdminAuthService();
        AdminDto adminDto = new AdminDto();
        collectAdminData(adminDto);
        createBtn.setDisable(true);
        Task<AdminRegisterationStatus> registerationTask = getAdminRegisterationStatusTask(adminAuthService, adminDto);
        new Thread(registerationTask).start();
    }

    private Task<AdminRegisterationStatus> getAdminRegisterationStatusTask(AdminAuthServiceInt adminAuthService, AdminDto adminDto) {
        Task<AdminRegisterationStatus> registerationTask = new Task<AdminRegisterationStatus>() {
            @Override
            protected AdminRegisterationStatus call() throws Exception {
                return adminAuthService.register(adminDto);
            }
        };
        registerationTask.setOnSucceeded(e -> {
            createBtn.setDisable(false);
            processRegisterationResult(registerationTask.getValue());
        });
        registerationTask.setOnFailed(e-> {
            createBtn.setDisable(false);
            showErrorPopup("Network Error","Could not connect to the server. Please check your connection.");
        });
        return registerationTask;
    }

    @FXML
    private void handleClear(ActionEvent event) {
        firstNameField.clear();
        lastNameField.clear();
        phoneField.clear();
        emailField.clear();
        countryField.clear();
        dobPicker.setValue(null);
        genderCombo.setValue(null);
        roleCombo.setValue(null);
    }

    @FXML
    private void handleBack(ActionEvent event) {
        ServerStageCoordinator.getInstance().switchToDashboard();
    }

    private void collectAdminData(AdminDto adminDto) {
        adminDto.setFirstName(firstNameField.getText());
        adminDto.setLastName(lastNameField.getText());
        adminDto.setPhoneNumber(phoneField.getText());
        adminDto.setEmail(emailField.getText());

        adminDto.setDateOfBirth(dobPicker.getValue());
        adminDto.setCountry(countryField.getText());
        adminDto.setGender(Gender.valueOf(genderCombo.getValue().toUpperCase()));
        adminDto.setRole(AdminRole.valueOf(roleCombo.getValue().toUpperCase()));

        adminDto.setStatus(AdminStatus.PENDING);

    }
    private void processRegisterationResult(AdminRegisterationStatus registerationStatus) {
        switch (registerationStatus) {
            case ADMINADDED -> {
                showInfoPopup("Success" , "Admin add successfully");
                handleClear(null);
            }
            case ADMINEMAILFOUNDED -> {
                showErrorPopup("Registration Failed","This email is already registered to another admin.");
                emailField.requestFocus();
            }
            case ADMINPHONEFOUNDED -> {
                showErrorPopup("Registration Failed", "This phone number is already in use.");
                phoneField.requestFocus();
            }
        }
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
    private void showInfoPopup(String title,String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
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
