package gov.iti.jets.controller;

import gov.iti.jets.callbacks.ClientConnectionImpl;
import gov.iti.jets.dto.BaseMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.rmiservices.ConversationServiceGetter;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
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
    private Long currentChatId;
    private boolean isGroupChat;
    private Long currentUserId;
    private String receiverPhone;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeMoreOptionsMenu();
        setupInputListeners();

        // Listen for incoming messages
        try {
            ClientConnectionImpl.getInstance().addMessageListener(this::onIncomingMessage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onIncomingMessage(BaseMessageDto msg) {
        System.out.println("ChatView received msg: " + msg);
        if (currentChatId != null && currentChatId.equals(msg.getChatId())) {
            // Check if it's from the other person (to avoid duplicating own messages if
            // server echoes back)
            // But usually server echoes or we display optimistically.
            // Here we displayed optimistic, so check if sender is NOT us.
            if (!msg.getSenderId().equals(currentUserId)) {
                String timestamp = formatTimestamp(msg.getSentAt());
                String senderName = null;
                if (isGroupChat) {
                    senderName = msg.getSenderName();
                    if (senderName == null)
                        senderName = msg.getSenderPhone();
                }
                addMessageBubble(msg.getContent(), false, timestamp, senderName);
            }
        }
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
        addMessageBubble(text, isOutgoing, timestamp, null);
    }

    private void addMessageBubble(String text, boolean isOutgoing, String timestamp, String senderName) {
        // Create bubble container
        HBox bubbleContainer = new HBox();
        bubbleContainer.setAlignment(isOutgoing ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        // Create bubble
        VBox bubble = new VBox(4);
        bubble.getStyleClass().add(isOutgoing ? "chat-bubble-outgoing" : "chat-bubble-incoming");
        bubble.setMaxWidth(400);

        // Sender Name (if provided and not outgoing)
        if (senderName != null && !isOutgoing) {
            Label nameLabel = new Label(senderName);
            nameLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1f1f1f;");
            bubble.getChildren().add(nameLabel);
        }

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
        scrollToBottom();
    }

    // ===== Event Handlers =====

    @FXML
    private void handleSendMessage() {
        String text = messageInput.getText().trim();
        if (!text.isEmpty()) {

            // 1. Optimistic UI update
            String timestampStr = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));
            addMessageBubble(text, true, timestampStr);
            messageInput.clear();

            // 2. Send to Server
            try {
                if (isGroupChat) {
                    GroupMessageDto groupMsgDto = new GroupMessageDto();
                    groupMsgDto.setGroupChatId(currentChatId);
                    groupMsgDto.setSenderId(currentUserId);
                    // Sender Phone/Name will be handled by server or session, but setting what we
                    // can
                    groupMsgDto.setSenderPhone(gov.iti.jets.model.UserSession.getInstance().getPhoneNumber());
                    groupMsgDto.setContent(text);
                    groupMsgDto.setSentAt(java.time.LocalDateTime.now());

                    ConversationServiceGetter.getConversationService().sendGroupMessage(groupMsgDto);
                    System.out.println("Group message sent to group " + currentChatId);

                } else {
                    PrivateMessageDto msgDto = new PrivateMessageDto();
                    msgDto.setChatId(currentChatId);
                    msgDto.setSenderId(currentUserId);
                    msgDto.setReciverPhone(receiverPhone);
                    msgDto.setSenderPhone(gov.iti.jets.model.UserSession.getInstance().getPhoneNumber());
                    msgDto.setContent(text);
                    msgDto.setSentAt(java.time.LocalDateTime.now());

                    ConversationServiceGetter.getConversationService().sendPrivateMessage(msgDto);
                    System.out.println("Message sent to " + receiverPhone);
                }

            } catch (Exception e) {
                e.printStackTrace();
                // TODO: Show error indicator
            }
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

    public void loadChat(Long chatId, String name, String imagePath, UserStatus status,
            List<? extends BaseMessageDto> messages, Long userId, String receiverPhone,
            boolean isGroup) {
        this.currentChatId = chatId;
        this.isGroupChat = isGroup;
        this.currentUserId = userId;
        this.receiverPhone = receiverPhone;

        // Set header info
        contactName.setText(name);
        updateStatusDisplay(status);
        loadContactImage(imagePath, name);

        // Clear existing messages
        messageContainer.getChildren().clear();

        // Load messages or show empty state
        if (messages == null || messages.isEmpty()) {
            emptyState.setVisible(true);
            emptyState.setManaged(true);
        } else {
            emptyState.setVisible(false);
            emptyState.setManaged(false);
            for (BaseMessageDto msg : messages) {
                boolean isOutgoing = false;
                if (msg.getSenderId() != null) {
                    isOutgoing = msg.getSenderId().equals(userId);
                }

                String timestamp = formatTimestamp(msg.getSentAt());
                String senderName = null;

                if (isGroup && !isOutgoing) {
                    senderName = msg.getSenderName();
                    if (senderName == null) {
                        senderName = msg.getSenderPhone();
                    }
                }

                addMessageBubble(msg.getContent(), isOutgoing, timestamp, senderName);
            }
        }
    }

    private void updateStatusDisplay(UserStatus status) {
        String text = "Offline";
        String color = "#747F8D";
        if (status != null) {
            switch (status) {
                case ONLINE_AVAILABLE:
                    text = "Available";
                    color = "#3BA55C";
                    break;
                case ONLINE_BUSY:
                    text = "Busy";
                    color = "#ED4245";
                    break;
                case ONLINE_AWAY:
                    text = "Away";
                    color = "#FAA61A";
                    break;
                default:
                    break;
            }
        }
        contactStatus.setText(text);
        contactStatus.setStyle("-fx-text-fill: " + color + ";");
    }

    private void loadContactImage(String imagePath, String name) {
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    Image img = new Image(imageFile.toURI().toString());
                    contactAvatarImage.setImage(img);
                    contactAvatarImage.setVisible(true);
                    return;
                }
            } catch (Exception e) {
                // Fallback to color circle
            }
        }
        // Generate color from name for avatar
        String hexColor = "#" + Integer.toHexString(name.hashCode()).substring(0, 6);
        if (hexColor.length() < 7)
            hexColor = "#5865F2";
        contactAvatar.setFill(Color.web(hexColor));
        contactAvatarImage.setVisible(false);
    }

    private String formatTimestamp(LocalDateTime time) {
        if (time == null)
            return "";
        return time.format(DateTimeFormatter.ofPattern("h:mm a"));
    }

    private void scrollToBottom() {
        // Double runLater to handle text wrapping layout delays
        javafx.application.Platform.runLater(() -> {
            messageScrollPane.layout();
            messageScrollPane.setVvalue(1.0);
            javafx.application.Platform.runLater(() -> {
                messageScrollPane.setVvalue(1.0);
            });
        });
    }
}
