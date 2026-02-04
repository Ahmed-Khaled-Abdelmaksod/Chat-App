package gov.iti.jets.controller;

import gov.iti.jets.callbacks.ClientConnectionImpl;
import gov.iti.jets.controller.cell.ContactSelectCell;
import gov.iti.jets.controller.cell.ContactSelectCell.ContactItem;
import gov.iti.jets.dto.ChatDto;
import gov.iti.jets.dto.ContactDto;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.interfaces.contact.ContactServiceInt;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.rmiservices.ContactServiceGetter;
import gov.iti.jets.rmiservices.ServiceFactory;
import gov.iti.jets.util.StageCoordinator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;

/**
 * Controller for the Contacts View with simple flat list.
 */
public class ContactsController implements Initializable {
    private static ContactsController instance;
    public static ContactsController getInstance() { return instance; }

    @FXML
    private Button btnAddContact;
    @FXML
    private ListView<ContactItem> contactsListView;

    // Status listener reference for cleanup
    private BiConsumer<String, UserStatus> statusListener;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            registerStatusListener();
            instance = this;
            refreshContactsList();
        } catch (SQLException | RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Registers a listener for contact status updates to refresh the list in
     * real-time.
     */
    private void registerStatusListener() {
        statusListener = (contactPhone, newStatus) -> {
            // Find the contact in our list and update their status
            for (ContactItem item : contactsListView.getItems()) {
                if (item.phone.equals(contactPhone)) {
                    item.status = newStatus;
                    // Refresh the list view to show updated status
                    contactsListView.refresh();
                    System.out.println("Contacts list updated: " + item.name + " is now " + newStatus);
                    break;
                }
            }
        };
        ClientConnectionImpl.getInstance().addStatusListener(statusListener);
    }

    public void refreshContactsList() throws SQLException, RemoteException {
        contactsListView.getItems().clear();
        // Apply custom cell factory with chat callback
        contactsListView.setCellFactory(listView -> new ContactListCell(this::openChat));

        Long userId = UserSession.getInstance().getUserId();
        if (userId == null) {
            System.err.println("User not logged in");
            return;
        }

        ContactServiceInt contactService = ContactServiceGetter.getContactService();
        List<ContactDto> contactDtos = contactService.getAllContacts(userId);
        for (ContactDto contactDto : contactDtos) {
            contactsListView.getItems().add(new ContactItem(contactDto));
        }
    }

    private void openChat(ContactItem contact) {
        try {
            Long userId = UserSession.getInstance().getUserId();
            if (userId == null) {
                System.err.println("User not logged in");
                return;
            }

            long contactId = Long.parseLong(contact.id);

            // Get or create chat with this contact
            ChatDto chat = ServiceFactory.getInstance()
                    .getChatService()
                    .getOrCreateChat(userId, contactId);

            // Store the chat to open and switch views
            UserSession.getInstance().setPendingChatToOpen(chat);
            StageCoordinator.getInstance().switchToView(StageCoordinator.MAIN_CHAT_VIEW);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error opening chat: " + e.getMessage());
        }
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
        private final Label initialsLabel;
        private final Label nameLabel;
        private final Label phoneLabel;
        private final Button chatBtn;
        private final java.util.function.Consumer<ContactItem> onChatClick;

        public ContactListCell(java.util.function.Consumer<ContactItem> onChatClick) {
            this.onChatClick = onChatClick;

            // Avatar
            avatar = new Circle(22);

            // Initials label (fallback when no avatar image)
            initialsLabel = new Label();
            initialsLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");

            // Status dot
            statusDot = new Circle(5);
            statusDot.setTranslateX(14);
            statusDot.setTranslateY(14);

            StackPane avatarPane = new StackPane(avatar, initialsLabel, statusDot);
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
                if (getItem() != null && onChatClick != null) {
                    onChatClick.accept(getItem());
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

                // --- Avatar: consistent with ContactSelectCell (use profilePicture) ---
                initialsLabel.setVisible(false);

                if (item.getProfilePicture() != null) {
                    Image image = new Image(
                            new ByteArrayInputStream(item.getProfilePicture())
                    );
                    avatar.setFill(new ImagePattern(image));
                } else {
                    avatar.setFill(Color.web(item.avatarColor));
                    initialsLabel.setText(buildInitials(item.name));
                    initialsLabel.setVisible(true);
                }

                // Status - use proper color mapping from ContactSelectCell
                String statusColor = ContactSelectCell.getStatusColor(item.status);
                statusDot.setFill(Color.web(statusColor));

                setGraphic(container);
            }
        }

        private String buildInitials(String name) {
            if (name == null || name.isBlank()) return "?";
            String[] parts = name.trim().split("\\s+");
            if (parts.length == 1) {
                return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
            } else {
                String a = parts[0].substring(0, 1);
                String b = parts[parts.length - 1].substring(0, 1);
                return (a + b).toUpperCase();
            }
        }
    }
}
