package gov.iti.jets.controller.dialog;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the Add Contact dialog.
 * Allows user to enter phone number and send invitation.
 */
public class AddContactDialogController implements Initializable {

    @FXML
    private TextField phoneNumberField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button btnClose;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnSend;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Setup validation listener - clear error when typing
        phoneNumberField.textProperty().addListener((obs, oldVal, newVal) -> {
            hideError();
            // Only allow digits
            if (newVal != null && !newVal.matches("\\d*")) {
                phoneNumberField.setText(oldVal);
            }
        });

        // Focus phone field
        phoneNumberField.requestFocus();
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    @FXML
    private void handleSendInvitation() {
        String phone = phoneNumberField.getText().trim();

        // Validate phone
        if (phone.isEmpty()) {
            showError("Please enter a phone number");
            return;
        }

        if (phone.length() < 10) {
            showError("Phone number must be at least 10 digits");
            return;
        }

        // Format full phone number
        String fullPhone = "+20" + phone;

        // TODO: Send invitation to server
        System.out.println("Sending invitation to: " + fullPhone);

        // Show success and close
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Invitation Sent");
        alert.setHeaderText(null);
        alert.setContentText("Invitation sent to " + fullPhone
                + "!\n\nThey will receive a notification to accept your contact request.");

        // Style the alert
        alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', sans-serif;");

        alert.showAndWait();
        closeDialog();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        phoneNumberField.setStyle("-fx-border-color: #ED4245; -fx-border-width: 2;");
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        phoneNumberField.setStyle("");
    }

    private void closeDialog() {
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }
}
