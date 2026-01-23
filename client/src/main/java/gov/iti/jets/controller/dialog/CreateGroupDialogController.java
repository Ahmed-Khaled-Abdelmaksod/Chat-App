package gov.iti.jets.controller.dialog;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Create Group dialog.
 * Modern design with contact cards showing avatar and name with checkbox
 * selection.
 */
public class CreateGroupDialogController implements Initializable {

    @FXML
    private TextField groupNameField;
    @FXML
    private Label nameErrorLabel;
    @FXML
    private VBox contactsContainer;
    @FXML
    private Label selectedCountLabel;
    @FXML
    private Button btnClose;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnCreate;

    private List<Contact> contacts = new ArrayList<>();
    private List<Contact> selectedMembers = new ArrayList<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadMockContacts();
        renderContacts();

        // Clear error on typing
        groupNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            hideError();
        });
    }

    private void loadMockContacts() {
        contacts.add(new Contact("1", "Ahmed Mohamed", "#5865F2"));
        contacts.add(new Contact("2", "Sara Ahmed", "#E74C3C"));
        contacts.add(new Contact("3", "Omar Khaled", "#9B59B6"));
        contacts.add(new Contact("4", "Nour Ibrahim", "#3BA55C"));
        contacts.add(new Contact("5", "Youssef Ali", "#E67E22"));
        contacts.add(new Contact("6", "Khaled Hassan", "#1ABC9C"));
        contacts.add(new Contact("7", "Mom", "#E91E63"));
        contacts.add(new Contact("8", "Dad", "#673AB7"));
    }

    private void renderContacts() {
        contactsContainer.getChildren().clear();

        for (Contact contact : contacts) {
            contactsContainer.getChildren().add(createContactCard(contact));
        }
    }

    private HBox createContactCard(Contact contact) {
        // Avatar
        Circle avatar = new Circle(22);
        avatar.setFill(Color.web(contact.color));

        // Initials on avatar
        Label initials = new Label(getInitials(contact.name));
        initials.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");

        StackPane avatarPane = new StackPane(avatar, initials);
        avatarPane.setMinWidth(50);

        // Name
        Label nameLabel = new Label(contact.name);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 500; -fx-text-fill: #2E3338;");
        nameLabel.setWrapText(false);
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        // Checkbox
        CheckBox checkBox = new CheckBox();
        checkBox.getStyleClass().add("contact-checkbox");
        checkBox.setSelected(selectedMembers.contains(contact));

        // Card container - create first so we can reference it
        HBox card = new HBox(avatarPane, nameLabel, checkBox);
        card.setSpacing(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("contact-select-card");

        // Set checkbox action after card is created
        checkBox.setOnAction(e -> {
            if (checkBox.isSelected()) {
                if (!selectedMembers.contains(contact)) {
                    selectedMembers.add(contact);
                }
            } else {
                selectedMembers.remove(contact);
            }
            updateSelectedCount();
            updateCardStyle(card, checkBox.isSelected());
        });

        // Make whole card clickable
        card.setOnMouseClicked(e -> {
            checkBox.setSelected(!checkBox.isSelected());
            checkBox.getOnAction().handle(null);
        });

        // Initial style
        updateCardStyle(card, checkBox.isSelected());

        return card;
    }

    private void updateCardStyle(HBox card, boolean selected) {
        if (selected) {
            card.setStyle(
                    "-fx-background-color: #EEF0FF; -fx-background-radius: 12; -fx-padding: 10 12; -fx-cursor: hand; -fx-border-color: #5865F2; -fx-border-radius: 12; -fx-border-width: 2;");
        } else {
            card.setStyle(
                    "-fx-background-color: #F8F9FA; -fx-background-radius: 12; -fx-padding: 10 12; -fx-cursor: hand; -fx-border-color: transparent; -fx-border-radius: 12; -fx-border-width: 2;");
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

    private void updateSelectedCount() {
        int count = selectedMembers.size();
        selectedCountLabel.setText(count + " selected");

        // Update button state - visual feedback
        if (count >= 2) {
            btnCreate.setDisable(false);
            btnCreate.setOpacity(1.0);
        } else {
            btnCreate.setDisable(false); // Keep enabled but show warning on click
            btnCreate.setOpacity(0.8);
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    @FXML
    private void handleCreateGroup() {
        String groupName = groupNameField.getText().trim();

        // Validate
        if (groupName.isEmpty()) {
            showError("Please enter a group name");
            groupNameField.requestFocus();
            return;
        }

        if (groupName.length() < 2) {
            showError("Group name must be at least 2 characters");
            groupNameField.requestFocus();
            return;
        }

        if (selectedMembers.size() < 2) {
            showError("Please select at least 2 members");
            return;
        }

        // TODO: Create group on server
        List<String> memberNames = selectedMembers.stream().map(c -> c.name).toList();
        System.out.println("Creating group: " + groupName + " with members: " + memberNames);

        // Show success and close
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Group Created");
        alert.setHeaderText(null);
        alert.setContentText("Group '" + groupName + "' created with " + selectedMembers.size() + " members!");
        alert.showAndWait();

        closeDialog();
    }

    private void showError(String message) {
        nameErrorLabel.setText(message);
        nameErrorLabel.setVisible(true);
        nameErrorLabel.setManaged(true);
    }

    private void hideError() {
        nameErrorLabel.setVisible(false);
        nameErrorLabel.setManaged(false);
    }

    private void closeDialog() {
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }

    // Data class for contacts
    private record Contact(String id, String name, String color) {
    }
}
