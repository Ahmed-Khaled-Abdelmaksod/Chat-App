package gov.iti.jets.ui.controllers;


import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        genderCombo.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));
        roleCombo.setItems(FXCollections.observableArrayList("Admin", "Super Admin"));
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

        // Mock creation logic
        String defaultPassword = "password123";
        String defaultStatus = "Active";
        System.out.println("Creating new admin: " + firstNameField.getText() + " as " + roleCombo.getValue() +
                " with default password '" + defaultPassword + "' and status '" + defaultStatus + "'");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Account Created");
        alert.setHeaderText(null);
        alert.setContentText("The new admin account has been successfully created.");
        alert.showAndWait();

        handleClear(null);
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
}
