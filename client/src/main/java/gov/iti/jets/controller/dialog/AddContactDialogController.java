package gov.iti.jets.controller.dialog;

import gov.iti.jets.controller.ContactsController;
import gov.iti.jets.dto.InvitationDto;
import gov.iti.jets.dto.UserDto;
import gov.iti.jets.interfaces.InvitationService;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.rmiservices.ContactServiceGetter;
import gov.iti.jets.rmiservices.InvitationServiceGetter;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.rmi.RemoteException;
import java.sql.SQLException;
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
    private void handleSendInvitation() throws SQLException, RemoteException, SQLException, RemoteException {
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

        InvitationService invitationService = InvitationServiceGetter.getInvitationService();
        UserDto userDto = new UserDto();
        userDto.setPhoneNumber(phone);

        InvitationDto invitationDto = new InvitationDto();
        invitationDto.setSenderId(UserSession.getInstance().getUserId());
        invitationDto.setPhoneNumber(phone);
        Long id =invitationService.createInvitation(invitationDto);
        String fullPhone = "+20" + phone;

        if(id == -1L){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invitation Not Sent");
            alert.setHeaderText(null);
            alert.setContentText("User with Phone:  " + fullPhone
                    + "doesn't exist!\n\nPlease Enter a valid phone number .");

            // Style the alert
            alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', sans-serif;");

            alert.showAndWait();
        }
        else if(id == -500L){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invitation Not Sent");
            alert.setHeaderText(null);
            alert.setContentText("Phone:  " + fullPhone
                    + "is already your number!\n\nYou can't send an invitation to yourself .");

            // Style the alert
            alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', sans-serif;");

            alert.showAndWait();

        }
        else if(id == -200L){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invitation Not Sent");
            alert.setHeaderText(null);
            alert.setContentText("You already sent an invitation to user with phone: " + fullPhone
                    + "\n\nplease wait for his response .");

            // Style the alert
            alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', sans-serif;");

            alert.showAndWait();

        }
        else if(id == -300L){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invitation Not Sent");
            alert.setHeaderText(null);
            alert.setContentText("You are already contacts with user with phone: " + fullPhone);

            // Style the alert
            alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', sans-serif;");

            alert.showAndWait();

        }

        else {
            // TODO: Send invitation to server
            System.out.println("Sending invitation to: " + fullPhone);

            // Show success and close
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Invitation Sent");
            alert.setHeaderText(null);
            if(id== -100L){

                alert.setContentText("User with phone:  " + fullPhone
                        + " already sent you an invitation!\n\nYou are now contacts");
                //NotificationsDialogController.getInstance().removeRequestBySenderPhone(phone);
                ContactsController.getInstance().refreshContactsList();

            }
            else{
                alert.setContentText("Invitation sent to " + fullPhone
                        + "!\n\nThey will receive a notification to accept your contact request.");
            }



            // Style the alert
            alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI', sans-serif;");

            alert.showAndWait();
        }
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
