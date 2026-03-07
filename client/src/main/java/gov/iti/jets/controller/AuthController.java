package gov.iti.jets.controller;

import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.dto.RegisterDto;
import gov.iti.jets.dto.UserDto;
import gov.iti.jets.exceptions.AuthenticationException;
import gov.iti.jets.interfaces.Authentication.AuthServiceInt;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.rmiservices.AuthServiceGetter;
import gov.iti.jets.util.*;
import gov.iti.jets.commonutil.FileUtil;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.rmi.RemoteException;
import java.util.ResourceBundle;
import java.util.Timer;

/**
 * Controller for the Authentication screens (Login & Register).
 * Handles user authentication UI interactions without backend logic.
 */
public class AuthController implements Initializable {

    @FXML
    private ImageView logoImage;

    // ===== Login Components =====
    @FXML
    private VBox loginCard;
    @FXML
    private TextField loginPhoneField;
    @FXML
    private PasswordField loginPasswordField;
    @FXML
    private Label loginPhoneError;
    @FXML
    private Label loginPasswordError;
    @FXML
    private Button loginButton;
    @FXML
    private TextField loginPasswordVisibleField;   // NEW
    @FXML
    private Button showPasswordButton;             // NEW

    // ===== Register Components =====
    @FXML
    private VBox registerCard;
    @FXML
    private StackPane profilePicturePane;
    @FXML
    private ImageView profileImageView;
    @FXML
    private VBox profilePlaceholder;
    @FXML
    private TextField registerPhoneField;
    @FXML
    private TextField displayNameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField registerPasswordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private ComboBox<String> genderCombo;
    @FXML
    private ComboBox<String> countryCombo;
    @FXML
    private DatePicker dobPicker;
    @FXML
    private TextArea bioField;

    // Error Labels for Register
    @FXML
    private Label registerPhoneError;
    @FXML
    private Label displayNameError;
    @FXML
    private Label emailError;
    @FXML
    private Label registerPasswordError;
    @FXML
    private Label confirmPasswordError;
    @FXML
    private Label genderError;
    @FXML
    private Label countryError;
    @FXML
    private Label dobError;

    // Selected profile picture file
    private File selectedProfilePicture;
    UserSession userSession = UserSession.getInstance();

    // Countries list
    private static final String[] COUNTRIES = {
            "Egypt",
            "United States",
            "United Kingdom",
            "Germany",
            "France",
            "United Arab Emirates",
            "Saudi Arabia",
            "India",
            "China",
            "Japan"
    };

    // Gender options
    private static final String[] GENDERS = {
            "Male",
            "Female"
    };

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize combo boxes based on which view is loaded
        initializeComboBoxes();

        // Setup input validation listeners
        setupValidationListeners();

        // keep password fields in sync and prepare toggle
        if (loginPasswordField != null && loginPasswordVisibleField != null) {
            // bidirectional bind text so both fields share same value
            loginPasswordVisibleField.textProperty().bindBidirectional(loginPasswordField.textProperty());

            // ensure visible property influences layout (TextField has managed=false when// hidden)
            loginPasswordVisibleField.managedProperty().bind(loginPasswordVisibleField.visibleProperty());

            // start hidden (masked)
            loginPasswordVisibleField.setVisible(false);
            loginPasswordField.setVisible(true);
        }

//         load logo
        try {
            byte[] imageBytes = null;
            try (InputStream inputStream = getClass().getResourceAsStream("/images/logo3.jpeg")) {
                if(inputStream != null){
                    imageBytes = inputStream.readAllBytes();
                }
            }
            if(imageBytes != null) {
                Image image = ImageUtils.bytesToImage(imageBytes);
                if (image != null) logoImage.setImage(image);
            }
        } catch (IOException e) {
        }
    }

    private void initializeComboBoxes() {
        // Gender combo
        if (genderCombo != null) {
            genderCombo.getItems().addAll(GENDERS);
        }

        // Country combo
        if (countryCombo != null) {
            countryCombo.getItems().addAll(COUNTRIES);
            countryCombo.setValue(COUNTRIES[0]); // Default to Egypt
        }
    }

    private void setupValidationListeners() {
        // Clear error states when user starts typing
        if (loginPhoneField != null) {
            loginPhoneField.textProperty()
                    .addListener((obs, oldVal, newVal) -> clearError(loginPhoneField, loginPhoneError));
        }
        if (loginPasswordField != null) {
            loginPasswordField.textProperty()
                    .addListener((obs, oldVal, newVal) -> clearError(loginPasswordField, loginPasswordError));
        }
        if (registerPhoneField != null) {
            registerPhoneField.textProperty()
                    .addListener((obs, oldVal, newVal) -> clearError(registerPhoneField, registerPhoneError));
        }
        if (displayNameField != null) {
            displayNameField.textProperty()
                    .addListener((obs, oldVal, newVal) -> clearError(displayNameField, displayNameError));
        }
        if (emailField != null) {
            emailField.textProperty().addListener((obs, oldVal, newVal) -> clearError(emailField, emailError));
        }
        if (registerPasswordField != null) {
            registerPasswordField.textProperty()
                    .addListener((obs, oldVal, newVal) -> clearError(registerPasswordField, registerPasswordError));
        }
        if (confirmPasswordField != null) {
            confirmPasswordField.textProperty()
                    .addListener((obs, oldVal, newVal) -> clearError(confirmPasswordField, confirmPasswordError));
        }
    }

    // ===== Event Handlers =====

    @FXML
    private void handleLogin() {
        boolean isValid = validateLoginFields();
        if (!isValid) return;

        String phone = loginPhoneField.getText().trim();
        String password = loginPasswordField.getText();
        if(ConfigManager.isSessionOpened(phone)) {
            NotificationsManager.showNotification("Already opened",phone + " is online already");
            return;
        }
        try {
            UserDto user = AuthServiceGetter.getAuthService()
                                .Login(new LoginDto(phone, password));

            if (user != null) {
                //showInfoAlert("Login Successful", "Welcome back!");

                userSession.setAll(user);
                userSession.setStatus("ONLINE_AVAILABLE"); // Force online status after login

                String url = FileUtil.saveProfilePicture(user.getPicture());
                userSession.setProfilePictureUrl(url);
                ConfigManager.updateState(phone, password, true, true);
                StageCoordinator.getInstance()
                        .switchToView(StageCoordinator.MAIN_CHAT_VIEW);
                // NOTE: registerClient moved to MainDashboardController.initialize()
            } else {
                showError(loginPasswordField, loginPasswordError,
                        "Invalid phone or password");
            }
        }
        catch (AuthenticationException e) {
            showError(loginPasswordField, loginPasswordError,
                    "Invalid phone or password");
        }
        catch (Exception e) {
            e.printStackTrace();
            showInfoAlert("Server Error",
                    "Unable to connect to server. Please try again later.");
        }
    }

    @FXML
    private void togglePasswordVisibility() {
        if (loginPasswordVisibleField == null || loginPasswordField == null || showPasswordButton == null) {
            return;
        }

        boolean currentlyVisible = loginPasswordVisibleField.isVisible();
        if (currentlyVisible) {
            // Hide plain text -> show masked
            loginPasswordVisibleField.setVisible(false);
            loginPasswordField.setVisible(true);
            // change icon back to eye
            ((Label) showPasswordButton.getGraphic()).setText("👁");
        } else {
            // Show plain text -> hide masked
            loginPasswordVisibleField.setVisible(true);
            loginPasswordField.setVisible(false);
            // change icon to crossed/closed eye
            ((Label) showPasswordButton.getGraphic()).setText("🙈");
        }

        // keep focus on the visible control and place caret at end
        if (loginPasswordVisibleField.isVisible()) {
            loginPasswordVisibleField.requestFocus();
            loginPasswordVisibleField.positionCaret(loginPasswordVisibleField.getText() == null ? 0 : loginPasswordVisibleField.getText().length());
        } else {
            loginPasswordField.requestFocus();
            loginPasswordField.positionCaret(loginPasswordField.getText() == null ? 0 : loginPasswordField.getText().length());
        }
    }

    @FXML
    private void handleRegister() {
        boolean isValid = validateRegisterFields();

        if (isValid) {

            String displayName = displayNameField.getText().trim();
            String firstName = displayName;
            String lastName = "";
            int idx = displayName.indexOf(' ');
            if (idx > 0) {
                firstName = displayName.substring(0, idx).trim();
                lastName = displayName.substring(idx + 1).trim();
            }

            byte[] profileBytes = null;
            if (selectedProfilePicture != null) {
                try {
                    profileBytes = ImageUtils.fileToBytes(selectedProfilePicture);
                } catch (IOException e) {
                    e.printStackTrace();
                    AlertUtils.showError("Image Error", "Failed to read selected profile picture.");
                    return;
                }
            }

            RegisterDto registerDto = new RegisterDto(
                    registerPhoneField.getText(),
                    firstName,
                    lastName,
                    emailField.getText(),
                    registerPasswordField.getText(),
                    genderCombo.getValue().toString(),
                    countryCombo.getValue().toString(),
                    dobPicker.getValue(),
                    bioField.getText(),
                    profileBytes);

            AuthServiceInt authService = AuthServiceGetter.getAuthService();
            if (authService == null) {
                AlertUtils.showError("Server Error", "Cannot reach Auth service. Is the server running?");
                return;
            }

            try {
                // Call remote service (may throw RemoteException or a remote-wrapped exception)
                UserDto createdUser = authService.Register(registerDto);

                if (createdUser != null) {
                    AlertUtils.showInfo("Registration Successful", "Welcome, " + createdUser.getFirstName());
                    userSession.setAll(createdUser, selectedProfilePicture);
                    StageCoordinator.getInstance().switchToView(StageCoordinator.MAIN_CHAT_VIEW);
                } else {
                    AlertUtils.showError("Registration Failed", "Server returned null user.");
                }
            } catch (RemoteException re) {
                re.printStackTrace();
                AlertUtils.showError("Network Error", "Failed to communicate with server: " + re.getMessage());
            } catch (Exception ex) {
                // Could be ValidationException thrown from server, wrapped or rethrown. Show
                ex.printStackTrace();
                AlertUtils.showError("Registration Error", ex.getMessage() == null ? "Unknown error" : ex.getMessage());
            }
        }
    }

    @FXML
    private void handleProfilePictureUpload() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Picture");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));

        Stage stage = (Stage) profilePicturePane.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            selectedProfilePicture = file;


            Image image = new Image(file.toURI().toString());
            profileImageView.setImage(image);
            profilePlaceholder.setVisible(false);

            profileImageView.setImage(image);

            // Disable preserve ratio to fill the circular area
            profileImageView.setPreserveRatio(false);

            // Get the circle diameter from the userAvatar circle
            double diameter = 55 * 2.0;
            profileImageView.setFitWidth(diameter);
            profileImageView.setFitHeight(diameter);

            // Center the image viewport to show the center of the image
            double imageWidth = image.getWidth();
            double imageHeight = image.getHeight();

            if (imageWidth > 0 && imageHeight > 0) {
                double aspectRatio = imageWidth / imageHeight;
                double targetRatio = 1.0; // Square target

                if (aspectRatio > targetRatio) {
                    // Image is wider - crop sides to center the content
                    double viewportWidth = imageHeight;
                    double xOffset = (imageWidth - viewportWidth) / 2.0;
                    profileImageView.setViewport(new javafx.geometry.Rectangle2D(xOffset, 0, viewportWidth, imageHeight));
                } else if (aspectRatio < targetRatio) {
                    // Image is taller - crop top/bottom to center the content
                    double viewportHeight = imageWidth;
                    double yOffset = (imageHeight - viewportHeight) / 2.0;
                    profileImageView.setViewport(new javafx.geometry.Rectangle2D(0, yOffset, imageWidth, viewportHeight));
                }

            System.out.println("Profile picture selected: " + file.getName());
        }
    }
    }

    @FXML
    private void showRegister() {
        loadView("/views/auth/Register.fxml");
    }

    @FXML
    private void showLogin() {
        loadView("/views/auth/Login.fxml");
    }

    // ===== Validation Methods =====

    private boolean validateLoginFields() {
        boolean isValid = true;

        // Validate phone
        if (loginPhoneField.getText().trim().isEmpty()) {
            showError(loginPhoneField, loginPhoneError, "Phone number is required");
            isValid = false;
        } else if (!loginPhoneField.getText().matches("\\d{10,}")) {
            showError(loginPhoneField, loginPhoneError, "Please enter a valid phone number");
            isValid = false;
        }

        // Validate password
        if (loginPasswordField.getText().isEmpty()) {
            showError(loginPasswordField, loginPasswordError, "Password is required");
            isValid = false;
        }

        return isValid;
    }

    private boolean validateRegisterFields() {
        boolean isValid = true;

        // Phone validation
        if (registerPhoneField.getText().trim().isEmpty()) {
            showError(registerPhoneField, registerPhoneError, "Phone number is required");
            isValid = false;
        } else if (!registerPhoneField.getText().matches("\\d{10,}")) {
            showError(registerPhoneField, registerPhoneError, "Enter a valid phone number (min 10 digits)");
            isValid = false;
        }

        // Display name validation
        if (displayNameField.getText().trim().isEmpty()) {
            showError(displayNameField, displayNameError, "Display name is required");
            isValid = false;
        } else if (displayNameField.getText().trim().length() < 2) {
            showError(displayNameField, displayNameError, "Name must be at least 2 characters");
            isValid = false;
        }

        // Email validation
        if (emailField.getText().trim().isEmpty()) {
            showError(emailField, emailError, "Email is required");
            isValid = false;
        } else if (!emailField.getText().matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            showError(emailField, emailError, "Please enter a valid email address");
            isValid = false;
        }

        // Password validation
        if (registerPasswordField.getText().isEmpty()) {
            showError(registerPasswordField, registerPasswordError, "Password is required");
            isValid = false;
        } else if (registerPasswordField.getText().length() < 6) {
            showError(registerPasswordField, registerPasswordError, "Password must be at least 6 characters");
            isValid = false;
        }

        // Confirm password validation
        if (confirmPasswordField.getText().isEmpty()) {
            showError(confirmPasswordField, confirmPasswordError, "Please confirm your password");
            isValid = false;
        } else if (!confirmPasswordField.getText().equals(registerPasswordField.getText())) {
            showError(confirmPasswordField, confirmPasswordError, "Passwords do not match");
            isValid = false;
        }

        // Gender validation
        if (genderCombo.getValue() == null) {
            showComboError(genderCombo, genderError, "Please select your gender");
            isValid = false;
        }

        // Country validation
        if (countryCombo.getValue() == null) {
            showComboError(countryCombo, countryError, "Please select your country");
            isValid = false;
        }

        // Date of birth validation
        if (dobPicker.getValue() == null) {
            showDatePickerError(dobPicker, dobError, "Please select your date of birth");
            isValid = false;
        }

        return isValid;
    }

    // ===== Helper Methods =====

    private void showError(TextField field, Label errorLabel, String message) {
        field.getStyleClass().add("error");
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void showError(PasswordField field, Label errorLabel, String message) {
        field.getStyleClass().add("error");
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void showComboError(ComboBox<?> combo, Label errorLabel, String message) {
        combo.getStyleClass().add("error");
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void showDatePickerError(DatePicker picker, Label errorLabel, String message) {
        picker.getStyleClass().add("error");
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError(TextField field, Label errorLabel) {
        field.getStyleClass().remove("error");
        if (errorLabel != null) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }

    private void clearError(PasswordField field, Label errorLabel) {
        field.getStyleClass().remove("error");
        if (loginPasswordVisibleField != null) {
            loginPasswordVisibleField.getStyleClass().remove("error");
        }
        if (errorLabel != null) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }

    private void loadView(String fxmlPath) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                System.err.println("FXML file not found: " + fxmlPath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Scene scene = loginCard != null ? loginCard.getScene() : registerCard.getScene();

            if (scene != null) {
                // Apply stylesheet
                scene.getStylesheets().clear();
                URL cssUrl = getClass().getResource("/styles/auth.css");
                if (cssUrl != null) {
                    scene.getStylesheets().add(cssUrl.toExternalForm());
                }
                scene.setRoot(root);
            }
        } catch (IOException e) {
            System.err.println("Error loading view: " + fxmlPath);
            e.printStackTrace();
        }
    }

    private void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ===== Getters for Profile Picture (for future use) =====

    public File getSelectedProfilePicture() {
        return selectedProfilePicture;
    }
}
