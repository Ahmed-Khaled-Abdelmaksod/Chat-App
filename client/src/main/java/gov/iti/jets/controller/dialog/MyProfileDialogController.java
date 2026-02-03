package gov.iti.jets.controller.dialog;

import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.interfaces.ConversationService;
import gov.iti.jets.interfaces.User.UserServiceInt;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.rmiservices.ConversationServiceGetter;
import gov.iti.jets.rmiservices.UserServiceGetter;
import gov.iti.jets.util.AlertUtils;
import gov.iti.jets.util.ImageUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;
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
    private Label emailLabel;
    @FXML
    private TextArea bioField;
    @FXML
    private Button btnAvailable;
    @FXML
    private Button btnBusy;
    @FXML
    private Button btnAway;
    @FXML
    private TextField displayNameField;
    @FXML
    private Button editNameBtn;

    private String currentStatus;
    private UserServiceInt userService;
    private UserSession userSession;
    private String newPictureUrl;
    private byte[] profileBytes;

    // Avatar sizing
    private static final double AVATAR_DIAMETER = 100.0; // px

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userService = UserServiceGetter.getUserService();
        userSession = UserSession.getInstance();

        loadUserData();
        loadProfilePictureIfExists();
        updateStatusButtons();
        newPictureUrl = userSession.getProfilePictureUrl();
        profileBytes = null;
        currentStatus = userSession.getStatus();
        displayNameField.setText(userSession.getDisplayName());
        updateStatusButtons();
    }

    private void loadUserData() {

        if (userSession.isLoggedIn()) {
            nameLabel.setText(userSession.getDisplayName());
            phoneLabel.setText(formatPhone(userSession.getPhoneNumber()));
            emailLabel.setText(userSession.getEmail());
            bioField.setText(userSession.getBio() != null ? userSession.getBio() : "");
            currentStatus = userSession.getStatus() != null ? userSession.getStatus() : "Available";
            initialsLabel.setText(getInitials(userSession.getDisplayName()));

            loadProfilePictureIfExists();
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

    /**
     * Load profile picture from session (if path exists) and set avatar.
     * If no image found, show initials.
     */
    private void loadProfilePictureIfExists() {
        try {
            String savedPath = userSession.getProfilePictureUrl();
            if (savedPath != null && !savedPath.isBlank()) {
                byte[] bytes = FileUtil.loadProfilePicture(savedPath);
                setAvatarImage(bytes);
            } else {
                showInitialsAvatar();
            }
        } catch (Exception e) {
            // fallback to initials on any error
            showInitialsAvatar();
        }
    }

    /**
     * Show initials (circle + initials label). Clears any ImageView.
     */
    private void showInitialsAvatar() {
        avatarPane.getChildren().clear();

        // circle base
        javafx.scene.shape.Circle circle = new javafx.scene.shape.Circle(AVATAR_DIAMETER / 2.0);
        circle.setStyle("-fx-fill: #5865F2;");

        // initials label
        initialsLabel.setText(getInitials(userSession.getDisplayName()));
        initialsLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;");

        avatarPane.getChildren().addAll(circle, initialsLabel);
    }

    /**
     * Create a circular ImageView from bytes and place into avatarPane.
     * Images are centered and cropped to fit the circular avatar properly.
     */
    private void setAvatarImage(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) {
            showInitialsAvatar();
            return;
        }

        Image image = ImageUtils.bytesToImage(imageBytes);
        ImageView iv = new ImageView(image);

        // Set image to fill the entire avatar area
        iv.setPreserveRatio(false);
        iv.setFitWidth(AVATAR_DIAMETER);
        iv.setFitHeight(AVATAR_DIAMETER);

        // Center the image viewport to show the center of the image
        // This creates a "cover" effect similar to CSS background-size: cover
        double imageWidth = image.getWidth();
        double imageHeight = image.getHeight();

        if (imageWidth > 0 && imageHeight > 0) {
            double aspectRatio = imageWidth / imageHeight;
            double targetRatio = 1.0; // Square target

            if (aspectRatio > targetRatio) {
                // Image is wider - crop sides to center the content
                double viewportWidth = imageHeight;
                double xOffset = (imageWidth - viewportWidth) / 2.0;
                iv.setViewport(new javafx.geometry.Rectangle2D(xOffset, 0, viewportWidth, imageHeight));
            } else if (aspectRatio < targetRatio) {
                // Image is taller - crop top/bottom to center the content
                double viewportHeight = imageWidth;
                double yOffset = (imageHeight - viewportHeight) / 2.0;
                iv.setViewport(new javafx.geometry.Rectangle2D(0, yOffset, imageWidth, viewportHeight));
            }
            // If aspectRatio == targetRatio, no viewport adjustment needed
        }

        // Clip to circle
        Circle clip = new Circle(AVATAR_DIAMETER / 2.0, AVATAR_DIAMETER / 2.0, AVATAR_DIAMETER / 2.0);
        iv.setClip(clip);

        avatarPane.getChildren().clear();
        avatarPane.getChildren().add(iv);
    }

    @FXML
    private void handleEditName() {

        boolean editing = displayNameField.isVisible();
        if (!editing) {
            displayNameField.setText(nameLabel.getText());
            displayNameField.setVisible(true);
            displayNameField.setManaged(true);
            nameLabel.setVisible(false);
            nameLabel.setManaged(false);
            displayNameField.requestFocus();
            displayNameField.selectAll();
        }
    }
    @FXML
    private void handleChangePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Profile Picture");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));

        Stage stage = (Stage) avatarPane.getScene().getWindow();
        File file = chooser.showOpenDialog(stage);

        if (file == null) return;

        try {
            profileBytes = ImageUtils.fileToBytes(file);

            newPictureUrl = FileUtil.saveProfilePicture(profileBytes);

            setAvatarImage(profileBytes);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Image Error", "Failed to process selected image.");
        } catch (IllegalArgumentException iae) {
            // thrown by FileUtil for invalid path or empty bytes
            AlertUtils.showError("File Error", iae.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Error", "Unexpected error while updating profile picture.");
        }
    }

    @FXML
    private void setAvailable() {
        currentStatus = UserStatus.ONLINE_AVAILABLE.toString();
        updateStatusButtons();
    }

    @FXML
    private void setBusy() {
        currentStatus = UserStatus.ONLINE_BUSY.toString();
        updateStatusButtons();
    }

    @FXML
    private void setAway() {
        currentStatus = UserStatus.ONLINE_AWAY.toString();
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
            case "ONLINE_AVAILABLE" -> btnAvailable.setStyle(activeStyle);
            case "ONLINE_BUSY" -> btnBusy.setStyle(activeStyle);
            case "ONLINE_AWAY" -> btnAway.setStyle(activeStyle);
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    @FXML
    private void handleSave() {
        String bio = bioField.getText().trim();

        if(bio != null &&
                !userSession.getBio().equals(bio)) {
            try {
                userService.updateBio(userSession.getUserId(), bio);
            } catch (Exception serverEx) {
                serverEx.printStackTrace();
                AlertUtils.showError("Server Error", "Failed to update bio: " + serverEx.getMessage());
            }
            userSession.setBio(bio);
        }

        if(profileBytes != null && !Objects.equals(userSession.getProfilePictureUrl(), newPictureUrl)){
            try {
                userService.updatePicture(profileBytes, userSession.getUserId());
            } catch (Exception serverEx) {
                serverEx.printStackTrace();
                AlertUtils.showError("Server Error", "Failed to upload picture to server: " + serverEx.getMessage());
            }
            userSession.setProfilePictureUrl(newPictureUrl);
        }

        if(currentStatus != null &&
                !currentStatus.equals(userSession.getStatus())) {
            try {
                // Use ConversationService to update status with broadcast to contacts
                ConversationService conversationService = ConversationServiceGetter.getConversationService();
                conversationService.updateMyStatus(userSession.getPhoneNumber(), UserStatus.valueOf(currentStatus));
            } catch (Exception serverEx) {

                serverEx.printStackTrace();
                AlertUtils.showError("Server Error", "Failed to update status: " + serverEx.getMessage());
            }
            userSession.setStatus(currentStatus);
        }

        if(displayNameField.getText() != null &&
                !displayNameField.getText().isBlank() &&
                !displayNameField.getText().equals(nameLabel)){
            try {
                userService.updateName(displayNameField.getText(), userSession.getUserId());
            } catch (Exception serverEx) {
                serverEx.printStackTrace();
                AlertUtils.showError("Server Error", "Failed to update Name: " + serverEx.getMessage());
            }
            userSession.setDisplayName(displayNameField.getText());
        }
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) bioField.getScene().getWindow();
        stage.close();
    }
}