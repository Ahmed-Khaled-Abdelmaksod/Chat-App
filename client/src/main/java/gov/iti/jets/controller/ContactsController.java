package gov.iti.jets.controller;

import gov.iti.jets.controller.cell.ContactSelectCell;
import gov.iti.jets.controller.cell.ContactSelectCell.ContactItem;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the Contacts View with simple flat list.
 */
public class ContactsController implements Initializable {

    @FXML
    private Button btnAddContact;
    @FXML
    private ListView<ContactItem> contactsListView;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeContactsList();
    }

    private void initializeContactsList() {
        // Apply custom cell factory
        contactsListView.setCellFactory(listView -> new ContactListCell());

        // Add mock contacts
        contactsListView.getItems().addAll(
                new ContactItem("1", "Ahmed Mohamed", "01012345678", "#5865F2", true),
                new ContactItem("2", "Sara Ahmed", "01098765432", "#E74C3C", true),
                new ContactItem("3", "Omar Khaled", "01155556666", "#9B59B6", false),
                new ContactItem("4", "Mom", "01011112222", "#3BA55C", true),
                new ContactItem("5", "Dad", "01033334444", "#E67E22", false),
                new ContactItem("6", "Khaled Hassan", "01077778888", "#1ABC9C", false),
                new ContactItem("7", "Nour Ibrahim", "01099990000", "#E91E63", true),
                new ContactItem("8", "Youssef Ali", "01066667777", "#673AB7", false));
    }

    @FXML
    private void showAddContactDialog() {
        try {
            URL fxmlUrl = getClass().getResource("/views/dialogs/AddContactDialog.fxml");
            if (fxmlUrl == null) {
                System.err.println("AddContactDialog.fxml not found");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Add Contact");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.UNDECORATED);

            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource("/styles/chat.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            URL authCss = getClass().getResource("/styles/auth.css");
            if (authCss != null) {
                scene.getStylesheets().add(authCss.toExternalForm());
            }

            dialogStage.setScene(scene);
            dialogStage.showAndWait();

        } catch (IOException e) {
            System.err.println("Error loading AddContactDialog");
            e.printStackTrace();
        }
    }

    // ===== Custom Cell for Contact List =====

    private static class ContactListCell extends ListCell<ContactItem> {
        private final HBox container;
        private final Circle avatar;
        private final Circle statusDot;
        private final Label nameLabel;
        private final Label phoneLabel;
        private final Button chatBtn;

        public ContactListCell() {
            // Avatar
            avatar = new Circle(22);

            // Status dot
            statusDot = new Circle(5);
            statusDot.setTranslateX(14);
            statusDot.setTranslateY(14);

            StackPane avatarPane = new StackPane(avatar, statusDot);
            avatarPane.setMinWidth(52);

            // Name
            nameLabel = new Label();
            nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2E3338;");

            // Phone
            phoneLabel = new Label();
            phoneLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #72767D;");

            VBox textBox = new VBox(nameLabel, phoneLabel);
            textBox.setSpacing(2);
            textBox.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(textBox, Priority.ALWAYS);

            // Chat button
            chatBtn = new Button("Chat");
            chatBtn.getStyleClass().add("contact-chat-btn");
            chatBtn.setOnAction(e -> {
                if (getItem() != null) {
                    System.out.println("Starting chat with: " + getItem().name);
                    // TODO: Open chat with this contact
                }
            });

            container = new HBox(avatarPane, textBox, chatBtn);
            container.setSpacing(12);
            container.setAlignment(Pos.CENTER_LEFT);
            container.setStyle("-fx-padding: 8 16; -fx-cursor: hand;");

            setGraphic(container);
            setText(null);
        }

        @Override
        protected void updateItem(ContactItem item, boolean empty) {
            super.updateItem(item, empty);

            if (empty || item == null) {
                setGraphic(null);
            } else {
                nameLabel.setText(item.name);
                phoneLabel.setText(item.phone);
                avatar.setFill(Color.web(item.avatarColor));

                // Status
                statusDot.setFill(item.isOnline ? Color.web("#3BA55C") : Color.web("#747F8D"));

                setGraphic(container);
            }
        }
    }
}
