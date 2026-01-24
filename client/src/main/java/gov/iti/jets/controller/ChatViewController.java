package gov.iti.jets.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

/**
 * Controller for the Chat Conversation View.
 * Handles message display and sending.
 */
public class ChatViewController implements Initializable {

    // Header
    @FXML
    private HBox chatHeader;
    @FXML
    private Circle contactAvatar;
    @FXML
    private ImageView contactAvatarImage;
    @FXML
    private Label contactName;
    @FXML
    private Label contactStatus;
    @FXML
    private Button btnCall;
    @FXML
    private Button btnVideo;
    @FXML
    private Button btnMore;

    // Message Area
    @FXML
    private ScrollPane messageScrollPane;
    @FXML
    private VBox messageContainer;
    @FXML
    private VBox emptyState;

    // Input Area
    @FXML
    private VBox inputArea;
    @FXML
    private Button btnAttach;
    @FXML
    private TextArea messageInput;
    @FXML
    private Button btnEmoji;
    @FXML
    private Button btnSend;

    // Context menu for more options
    private ContextMenu moreOptionsMenu;

    // Current chat info
    private String currentChatId;
    private boolean isGroupChat;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeMoreOptionsMenu();
        setupInputListeners();

        // Add some mock messages for demonstration
        addMockMessages();
    }

    private void initializeMoreOptionsMenu() {
        moreOptionsMenu = new ContextMenu();

        MenuItem viewProfile = new MenuItem("View Profile");
        viewProfile.setOnAction(e -> handleViewProfile());

        MenuItem blockContact = new MenuItem("Block Contact");
        blockContact.setOnAction(e -> handleBlockContact());

        MenuItem clearChat = new MenuItem("Clear Chat History");
        clearChat.setOnAction(e -> handleClearChat());

        moreOptionsMenu.getItems().addAll(viewProfile, blockContact, new SeparatorMenuItem(), clearChat);
    }

    private void setupInputListeners() {
        // Send on Enter (Shift+Enter for new line)
        messageInput.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER") && !event.isShiftDown()) {
                event.consume();
                handleSendMessage();
            }
        });

        // Auto-resize text area
        messageInput.textProperty().addListener((obs, oldVal, newVal) -> {
            int lines = newVal.split("\n").length;
            messageInput.setPrefRowCount(Math.min(lines, 5));
        });
    }

    private void addMockMessages() {
        // Hide empty state and show messages
        emptyState.setVisible(false);
        emptyState.setManaged(false);

        // Add sample incoming message
        addMessageBubble("Hey! How are you doing?", false, "10:30 AM");
        addMessageBubble("I'm working on the chat project", false, "10:31 AM");

        // Add sample outgoing message
        addMessageBubble("Hi! I'm doing great, thanks!", true, "10:32 AM");
        addMessageBubble("That sounds awesome! Need any help?", true, "10:32 AM");

        // Add another incoming message
        addMessageBubble("Yes! Can you review the UI design?", false, "10:35 AM");
    }

    private void addMessageBubble(String text, boolean isOutgoing, String timestamp) {
        // Create bubble container
        HBox bubbleContainer = new HBox();
        bubbleContainer.setAlignment(isOutgoing ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        // Create bubble
        VBox bubble = new VBox(4);
        bubble.getStyleClass().add(isOutgoing ? "chat-bubble-outgoing" : "chat-bubble-incoming");
        bubble.setMaxWidth(400);

        // Message text
        Label messageLabel = new Label(text);
        messageLabel.getStyleClass().add("message-text");
        messageLabel.setWrapText(true);

        // Timestamp
        Label timeLabel = new Label(timestamp);
        timeLabel.getStyleClass().add("message-timestamp");
        if (isOutgoing) {
            timeLabel.getStyleClass().add("message-timestamp-outgoing");
        }

        bubble.getChildren().addAll(messageLabel, timeLabel);
        bubbleContainer.getChildren().add(bubble);

        messageContainer.getChildren().add(bubbleContainer);

        // Scroll to bottom
        messageScrollPane.layout();
        messageScrollPane.setVvalue(1.0);
    }

    // ===== Event Handlers =====

    @FXML
    private void handleSendMessage() {
        String text = messageInput.getText().trim();
        if (!text.isEmpty()) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));
            addMessageBubble(text, true, timestamp);
            messageInput.clear();

            // TODO: Send message to server
            System.out.println("Sending message: " + text);
        }
    }

    @FXML
    private void handleAttachment() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select File to Send");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx", "*.txt"));

        Stage stage = (Stage) btnAttach.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            System.out.println("File selected: " + file.getName());
            // TODO: Handle file upload
            addMessageBubble("📎 " + file.getName(), true,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a")));
        }
    }

    @FXML
    private void showEmojiPicker() {
        // Simple emoji insertion for now
        messageInput.appendText("😊");
        // TODO: Show proper emoji picker popup
    }

    @FXML
    private void handleVoiceCall() {
        System.out.println("Starting voice call...");
        // TODO: Implement voice call (Bonus feature)
        showNotImplementedAlert("Voice Call");
    }

    @FXML
    private void handleVideoCall() {
        System.out.println("Starting video call...");
        // TODO: Implement video call (Bonus feature)
        showNotImplementedAlert("Video Call");
    }

    @FXML
    private void showMoreOptions() {
        moreOptionsMenu.show(btnMore,
                btnMore.localToScreen(btnMore.getBoundsInLocal()).getMinX(),
                btnMore.localToScreen(btnMore.getBoundsInLocal()).getMaxY());
    }

    // ===== More Options Handlers =====

    private void handleViewProfile() {
        System.out.println("Viewing profile...");
        // TODO: Show contact profile
    }

    private void handleBlockContact() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Block Contact");
        alert.setHeaderText("Block this contact?");
        alert.setContentText("They won't be able to message you, and you won't see their status.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                System.out.println("Contact blocked");
                // TODO: Implement blocking
            }
        });
    }

    private void handleClearChat() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Clear Chat");
        alert.setHeaderText("Clear chat history?");
        alert.setContentText("This action cannot be undone.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                messageContainer.getChildren().clear();
                emptyState.setVisible(true);
                emptyState.setManaged(true);
                messageContainer.getChildren().add(emptyState);
            }
        });
    }

    private void showNotImplementedAlert(String feature) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(feature);
        alert.setHeaderText(feature + " - Coming Soon!");
        alert.setContentText("This feature will be implemented in a future update.");
        alert.showAndWait();
    }

    // ===== Public Methods (Called from MainDashboard) =====

    public void loadChat(String chatId, String name, boolean isOnline, boolean isGroup) {
        this.currentChatId = chatId;
        this.isGroupChat = isGroup;

        contactName.setText(name);
        contactStatus.setText(isOnline ? "Online" : "Offline");
        contactStatus.setStyle(isOnline ? "-fx-text-fill: #3BA55C;" : "-fx-text-fill: #747F8D;");

        // Clear and load messages
        messageContainer.getChildren().clear();
        emptyState.setVisible(false);
        emptyState.setManaged(false);

        // TODO: Load messages from server/cache
    }
}
