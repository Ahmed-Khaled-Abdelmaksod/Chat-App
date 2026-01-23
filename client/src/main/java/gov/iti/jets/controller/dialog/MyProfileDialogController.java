package gov.iti.jets.controller.dialog;

import gov.iti.jets.model.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for My Profile dialog.
 * Allows user to edit bio, status, and profile photo.
 */
public class MyProfileDialogController implements Initializable {

    @FXML
    private StackPane avatarPane;
    @FXML
    private Label initialsLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label phoneLabel;
    @FXML
    private TextArea bioField;
    @FXML
    private Button btnAvailable;
    @FXML
    private Button btnBusy;
    @FXML
    private Button btnAway;

    private String currentStatus = "Available";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadUserData();
        updateStatusButtons();
    }

    private void loadUserData() {
        UserSession session = UserSession.getInstance();

        if (session.isLoggedIn()) {
            nameLabel.setText(session.getDisplayName());
            phoneLabel.setText(formatPhone(session.getPhoneNumber()));
            bioField.setText(session.getBio() != null ? session.getBio() : "");
            currentStatus = session.getStatus() != null ? session.getStatus() : "Available";
            initialsLabel.setText(getInitials(session.getDisplayName()));
        } else {
            // Demo data
            nameLabel.setText("John Doe");
            phoneLabel.setText("+20 101 234 5678");
            bioField.setText("Hello! I'm using JConnect.");
            initialsLabel.setText("JD");
        }
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty())
            return "?";
        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private String formatPhone(String phone) {
        if (phone == null)
            return "";
        return "+20 " + phone;
    }

    @FXML
    private void handleChangePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Profile Picture");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));

        Stage stage = (Stage) avatarPane.getScene().getWindow();
        File file = chooser.showOpenDialog(stage);

        if (file != null) {
            System.out.println("Selected photo: " + file.getName());
            // TODO: Update avatar display and save to session
        }
    }

    @FXML
    private void setAvailable() {
        currentStatus = "Available";
        updateStatusButtons();
    }

    @FXML
    private void setBusy() {
        currentStatus = "Busy";
        updateStatusButtons();
    }

    @FXML
    private void setAway() {
        currentStatus = "Away";
        updateStatusButtons();
    }

    private void updateStatusButtons() {
        // Reset all
        btnAvailable.setStyle("");
        btnBusy.setStyle("");
        btnAway.setStyle("");

        // Highlight selected
        String activeStyle = "-fx-background-color: #5865F2; -fx-text-fill: white;";
        switch (currentStatus) {
            case "Available" -> btnAvailable.setStyle(activeStyle);
            case "Busy" -> btnBusy.setStyle(activeStyle);
            case "Away" -> btnAway.setStyle(activeStyle);
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    @FXML
    private void handleSave() {
        String bio = bioField.getText().trim();

        // Save to session
        UserSession session = UserSession.getInstance();
        session.setBio(bio);
        session.setStatus(currentStatus);

        System.out.println("Profile saved - Bio: " + bio + ", Status: " + currentStatus);

        // Show confirmation
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Saved");
        alert.setHeaderText(null);
        alert.setContentText("Profile updated successfully!");
        alert.showAndWait();

        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) bioField.getScene().getWindow();
        stage.close();
    }
}
