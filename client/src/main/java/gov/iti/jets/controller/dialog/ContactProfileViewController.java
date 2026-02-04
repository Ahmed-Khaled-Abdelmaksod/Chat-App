package gov.iti.jets.controller.dialog;

import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.dto.ContactDto;
import gov.iti.jets.util.ImageUtils;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Read-only profile view for other users.
 */
public class ContactProfileViewController implements Initializable {

    @FXML
    private StackPane avatarPane;
    @FXML
    private Label initialsLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label phoneLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private TextArea bioArea;

    private static final double AVATAR_DIAMETER = 96.0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // nothing by default; content is set via setContact(...)
    }

    /**
     * Populate UI with contact info.
     * @param userId optional id (can be null)
     * @param name display name
     * @param phone phone (raw)
     * @param profilePicturePath optional local filepath (can be null)
     * @param bio optional bio text (can be null)
     * @param status optional status label text (e.g., "Available")
     */
    public void setContact(Long userId, String name, String phone, String profilePicturePath, String bio, String status) {
        nameLabel.setText(name != null ? name : "Unknown");
        phoneLabel.setText(formatPhone(phone));
        statusLabel.setText(status != null ? status : "Offline");
        bioArea.setText(bio != null ? bio : "");
        initialsLabel.setText(getInitials(name));

        if (profilePicturePath != null && !profilePicturePath.isBlank()) {
            try {
                // try to read file bytes and set avatar image
                byte[] bytes = null;
                try {
                    // If you store full path, FileUtil.loadProfilePicture can be used.
                    bytes = FileUtil.loadProfilePicture(profilePicturePath);
                } catch (Exception ignore) {
                    // fallback: load file directly if path is a file path
                    File f = new File(profilePicturePath);
                    if (f.exists()) {
                        bytes = java.nio.file.Files.readAllBytes(f.toPath());
                    }
                }
                if (bytes != null && bytes.length > 0) {
                    setAvatarImage(bytes);
                    return;
                }
            } catch (IOException e) {
                // ignore and show initials
                e.printStackTrace();
            }
        }

        // fallback to initials avatar
        showInitialsAvatar();
    }

    private String formatPhone(String phone) {
        if (phone == null || phone.isBlank()) return "";
        // if phone already contains + or country code, show as is; otherwise prefix +20 like your app
        if (phone.startsWith("+")) return phone;
        return "+20 " + phone;
    }

    private String getInitials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private void showInitialsAvatar() {
        avatarPane.getChildren().clear();

        javafx.scene.shape.Circle circle = new javafx.scene.shape.Circle(AVATAR_DIAMETER / 2.0);
        circle.setStyle("-fx-fill: #5865F2;");

        initialsLabel.setText(initialsLabel.getText()); // already set
        initialsLabel.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white;");

        avatarPane.getChildren().addAll(circle, initialsLabel);
    }

    private void setAvatarImage(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) {
            showInitialsAvatar();
            return;
        }

        Image image = ImageUtils.bytesToImage(imageBytes);
        if (image == null) {
            showInitialsAvatar();
            return;
        }

        ImageView iv = new ImageView(image);
        iv.setPreserveRatio(false);
        iv.setFitWidth(AVATAR_DIAMETER);
        iv.setFitHeight(AVATAR_DIAMETER);

        // center-crop logic (same as MyProfileDialogController)
        double imageWidth = image.getWidth();
        double imageHeight = image.getHeight();

        if (imageWidth > 0 && imageHeight > 0) {
            double aspectRatio = imageWidth / imageHeight;
            double targetRatio = 1.0;
            if (aspectRatio > targetRatio) {
                double viewportWidth = imageHeight;
                double xOffset = (imageWidth - viewportWidth) / 2.0;
                iv.setViewport(new javafx.geometry.Rectangle2D(xOffset, 0, viewportWidth, imageHeight));
            } else if (aspectRatio < targetRatio) {
                double viewportHeight = imageWidth;
                double yOffset = (imageHeight - viewportHeight) / 2.0;
                iv.setViewport(new javafx.geometry.Rectangle2D(0, yOffset, imageWidth, viewportHeight));
            }
        }

        // Clip to circle
        Circle clip = new Circle(AVATAR_DIAMETER / 2.0, AVATAR_DIAMETER / 2.0, AVATAR_DIAMETER / 2.0);
        iv.setClip(clip);

        avatarPane.getChildren().clear();
        avatarPane.getChildren().add(iv);
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) bioArea.getScene().getWindow();
        stage.close();
    }
}
