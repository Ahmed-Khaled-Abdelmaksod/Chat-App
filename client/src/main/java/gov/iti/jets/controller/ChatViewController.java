package gov.iti.jets.controller;

import gov.iti.jets.callbacks.ClientConnectionImpl;
import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.controller.cell.ContactSelectCell;
import gov.iti.jets.controller.dialog.ContactProfileViewController;
import gov.iti.jets.dto.AttachmentDto;
import gov.iti.jets.dto.BaseMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.rmiservices.ConversationServiceGetter;
import gov.iti.jets.util.AlertUtils;
import gov.iti.jets.util.ImageUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.VideoTrack;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;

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

    @FXML
    private ImageView logoImage;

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
    private String receiverBio;
    private Image receiverProfileImage;
    private String receiverProfileImagePath;

    // Status listener reference
    private BiConsumer<String, UserStatus> statusListener;

    // Callback to notify when a message is sent (chatId, lastMessage)
    private BiConsumer<Long, String> onMessageSentCallback;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeMoreOptionsMenu();
        setupInputListeners();
        registerStatusListener();

        // Initially disable input until a chat/receiver is selected
        setInputEnabled(false);

        // Listen for incoming messages
        try {
            ClientConnectionImpl.getInstance().addMessageListener(this::onIncomingMessage);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // load logo
        try {
            byte[] imageBytes = null;
            try (InputStream inputStream = getClass().getResourceAsStream("/images/logo4.png")) {
                if (inputStream != null) {
                    imageBytes = inputStream.readAllBytes();
                }
            }
            if (imageBytes != null) {
                Image image = ImageUtils.bytesToImage(imageBytes);
                if (image != null)
                    logoImage.setImage(image);
            }
        } catch (IOException e) {
        }
    }

    private void onIncomingMessage(BaseMessageDto msg) {
        System.out.println("ChatView received msg: " + msg);
        System.out.println("Message from " + msg.getSenderName());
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
                if (msg.getAttachmentDto() != null &&
                        msg.getAttachmentDto().getBytesArr() != null &&
                        msg.getAttachmentDto().getBytesArr().length > 0) {
                    AttachmentDto attachment = msg.getAttachmentDto();

                    try {
                        String url = FileUtil.saveFile(
                                attachment.getBytesArr(),
                                msg.getSenderId() + "\\Attachments",
                                attachment.getFileName());

                        addAttachmentBubble(new File(url), url, attachment.getBytesArr(), false, timestamp,
                                attachment.getFileName());
                    } catch (IOException e) {
                        e.printStackTrace();
                        System.out.println("IOException in onIncomingMessage");
                    }
                } else {
                    addMessageBubble(msg.getContent(), false, timestamp, senderName);
                }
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
        // Prevent sending if no chat / receiver selected (extra guard)
        if (!canSendInCurrentChat()) {
            AlertUtils.showError("No chat selected", "Please select a chat or receiver before sending messages.");
            return;
        }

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
                    groupMsgDto.setSenderName(UserSession.getInstance().getDisplayName());
                    groupMsgDto.setGroupName(contactName.getText());
                    ConversationServiceGetter.getConversationService().sendGroupMessage(groupMsgDto);
                    System.out.println("Group message sent to group " + currentChatId);

                    // Notify chat list update
                    if (onMessageSentCallback != null) {
                        onMessageSentCallback.accept(currentChatId, text);
                    }

                } else {
                    PrivateMessageDto msgDto = new PrivateMessageDto();
                    msgDto.setChatId(currentChatId);
                    msgDto.setSenderId(currentUserId);
                    msgDto.setReciverPhone(receiverPhone);
                    msgDto.setSenderPhone(gov.iti.jets.model.UserSession.getInstance().getPhoneNumber());
                    msgDto.setContent(text);
                    msgDto.setSentAt(java.time.LocalDateTime.now());
                    msgDto.setSenderName(UserSession.getInstance().getDisplayName());
                    ConversationServiceGetter.getConversationService().sendPrivateMessage(msgDto);
                    System.out.println("Message sent to " + receiverPhone);

                    // Notify chat list update
                    if (onMessageSentCallback != null) {
                        onMessageSentCallback.accept(currentChatId, text);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                // TODO: Show error indicator
            }
        }
    }

    @FXML
    private void handleAttachment() {
        // Prevent attachment if no chat / receiver selected (extra guard)
        if (!canSendInCurrentChat()) {
            AlertUtils.showError("No chat selected", "Please select a chat or receiver before attaching files.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select File to Send");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx", "*.txt"));

        Stage stage = (Stage) btnAttach.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile == null)
            return;

        try {
            // Read bytes
            byte[] fileBytes = gov.iti.jets.commonutil.FileUtil.fileToBytes(selectedFile);
            if (fileBytes == null) {
                AlertUtils.showError("File error", "Failed to read file.");
                return;
            }

            // Save locally to attachments folder
            String savedPath = gov.iti.jets.commonutil.FileUtil.saveFile(
                    fileBytes, "attachments", selectedFile.getName());

            // Build attachment DTO (you already do this)
            AttachmentDto attachmentDto = new AttachmentDto(
                    currentUserId,
                    selectedFile.getName(),
                    "file/" + selectedFile.getName().substring(
                            Math.max(0, selectedFile.getName().lastIndexOf('.') + 1)),
                    fileBytes);

            // Create message DTO and send to server (optimistic UI)
            if (isGroupChat) {
                try {
                    GroupMessageDto msgDto = new GroupMessageDto();
                    msgDto.setGroupChatId(currentChatId);
                    msgDto.setSenderId(currentUserId);
                    msgDto.setAttachmentDto(attachmentDto);
                    msgDto.setSenderPhone(gov.iti.jets.model.UserSession.getInstance().getPhoneNumber());
                    msgDto.setSentAt(java.time.LocalDateTime.now());
                    msgDto.setSenderName(UserSession.getInstance().getDisplayName());
                    msgDto.setGroupName(contactName.getText());
                    ConversationServiceGetter.getConversationService().sendGroupMessage(msgDto);
                    System.out.println("Message with attachment sent to " + receiverPhone);

                    // Notify chat list update
                    if (onMessageSentCallback != null) {
                        onMessageSentCallback.accept(currentChatId, "📎 Attachment");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    // Optionally mark the bubble as failed (future improvement)
                }
            } else {
                try {
                    PrivateMessageDto msgDto = new PrivateMessageDto();
                    msgDto.setChatId(currentChatId);
                    msgDto.setSenderId(currentUserId);
                    msgDto.setReciverPhone(receiverPhone);
                    msgDto.setAttachmentDto(attachmentDto);
                    msgDto.setSenderPhone(gov.iti.jets.model.UserSession.getInstance().getPhoneNumber());
                    msgDto.setSentAt(java.time.LocalDateTime.now());
                    msgDto.setSenderName(UserSession.getInstance().getDisplayName());
                    ConversationServiceGetter.getConversationService().sendPrivateMessage(msgDto);
                    System.out.println("Message with attachment sent to " + receiverPhone);

                    // Notify chat list update
                    if (onMessageSentCallback != null) {
                        onMessageSentCallback.accept(currentChatId, "📎 Attachment");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    // Optionally mark the bubble as failed (future improvement)
                }
            }

            // Add preview bubble to chat (outgoing)
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));
            addAttachmentBubble(selectedFile, savedPath, fileBytes, true, timestamp, selectedFile.getName());

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("File Error", "Error while attaching file.");
        }
    }

    private void addAttachmentBubble(File selectedFile, String savedPath, byte[] fileBytes, boolean isOutgoing,
            String timestamp, String fileName) {
        HBox bubbleContainer = new HBox();
        bubbleContainer.setAlignment(isOutgoing ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        VBox bubble = new VBox(6);
        bubble.getStyleClass().add(isOutgoing ? "chat-bubble-outgoing" : "chat-bubble-incoming");
        bubble.setMaxWidth(400);

        // Decide if image or not by simple extension check
        String nameLower = selectedFile.getName().toLowerCase();
        boolean isImage = nameLower.endsWith(".png") || nameLower.endsWith(".jpg")
                || nameLower.endsWith(".jpeg") || nameLower.endsWith(".gif")
                || nameLower.endsWith(".bmp") || nameLower.endsWith(".webp");

        if (isImage) {
            // Image preview (scale down to fit)
            try {
                Image img = new Image(
                        savedPath == null ? selectedFile.toURI().toString() : new File(savedPath).toURI().toString(),
                        240, 0, true, true);
                ImageView iv = new ImageView(img);
                iv.setPreserveRatio(true);
                iv.setFitWidth(240);
                iv.setSmooth(true);
                iv.setCache(true);

                // Clicking image opens the file
                iv.setOnMouseClicked(ev -> {
                    if (savedPath != null) {
                        try {
                            FileUtil.loadFile(savedPath);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                });

                bubble.getChildren().add(iv);
            } catch (Exception ex) {
                // fallback to filename if image loading fails
                Hyperlink link = new Hyperlink("📎 " + selectedFile.getName());
                link.setOnAction(ev -> {
                    if (savedPath != null) {
                        try {
                            FileUtil.loadFile(savedPath);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                });
                bubble.getChildren().add(link);
            }
        } else {
            // Non-image — show icon + clickable link + size (optional)
            HBox fileRow = new HBox(8);
            fileRow.setAlignment(Pos.CENTER_LEFT);

            Label clipIcon = new Label("📎");
            clipIcon.setStyle("-fx-font-size: 16px;");

            Hyperlink link = new Hyperlink(fileName);
            link.setOnAction(ev -> {
                if (savedPath != null) {
                    try {
                        FileUtil.loadFile(savedPath);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });

            long sizeKb = fileBytes == null ? -1 : (fileBytes.length / 1024);
            Label sizeLabel = new Label(sizeKb >= 0 ? (sizeKb + " KB") : "");
            sizeLabel.getStyleClass().add("message-attach-size");

            fileRow.getChildren().addAll(clipIcon, link, sizeLabel);
            bubble.getChildren().add(fileRow);
        }

        // Timestamp
        Label timeLabel = new Label(timestamp);
        timeLabel.getStyleClass().add("message-timestamp");
        if (isOutgoing)
            timeLabel.getStyleClass().add("message-timestamp-outgoing");
        bubble.getChildren().add(timeLabel);

        bubbleContainer.getChildren().add(bubble);
        messageContainer.getChildren().add(bubbleContainer);

        scrollToBottom();
    }

    @FXML
    private void showEmojiPicker() {
        // Simple emoji insertion for now
        if (!canSendInCurrentChat()) {
            AlertUtils.showError("No chat selected", "Please select a chat to use emojis.");
            return;
        }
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

    @FXML
    private void handleViewProfile() {
        // if no chat selected
        if (currentChatId == null && (receiverPhone == null || receiverPhone.isBlank())) {
            AlertUtils.showError("No contact", "Select a contact to view profile.");
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dialogs/ContactProfileView.fxml"));
            Parent root = loader.load();

            root.getStylesheets().add(
                    getClass().getResource("/styles/contact-profile.css").toExternalForm());

            ContactProfileViewController ctrl = loader.getController();

            String name = contactName != null ? contactName.getText() : null;
            String phone = receiverPhone;
            String status = contactStatus != null ? contactStatus.getText() : null;

            ctrl.setContact(null, name, phone, receiverProfileImagePath, receiverBio, status);

            Stage stage = new Stage();
            stage.setTitle(name != null ? name : "Contact");
            stage.initOwner(btnMore.getScene().getWindow());
            stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            stage.setResizable(false);

            Scene scene = new Scene(root);
            // Optionally add your app stylesheet
            // scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());

            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Error", "Failed to open profile view.");
        }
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
            boolean isGroup, String bio) {
        this.currentChatId = chatId;
        this.isGroupChat = isGroup;
        this.currentUserId = userId;
        this.receiverPhone = receiverPhone;

        // Enable/disable input according to whether the chat is valid
        boolean canSend = canSendInCurrentChat();
        setInputEnabled(canSend);

        UserSession.getInstance().setCurrentOpenedChat(chatId);
        // Set header info
        contactName.setText(name);
        updateStatusDisplay(status);
        loadChatImage(imagePath, name);

        receiverBio = bio;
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
                if (msg.getAttachmentDto() == null ||
                        msg.getAttachmentDto().getBytesArr() == null ||
                        msg.getAttachmentDto().getBytesArr().length == 0) {
                    // addMessageBubble(msg.getContent(), isOutgoing, timestamp);
                    String senderName = null;

                    if (isGroup && !isOutgoing) {
                        senderName = msg.getSenderName();
                        if (senderName == null) {
                            senderName = msg.getSenderPhone();
                        }
                    }
                    addMessageBubble(msg.getContent(), isOutgoing, timestamp, senderName);
                } else {
                    AttachmentDto attachment = msg.getAttachmentDto();

                    try {
                        String url = FileUtil.saveFile(
                                attachment.getBytesArr(),
                                msg.getSenderId() + "\\Attachments",
                                attachment.getFileName());

                        addAttachmentBubble(new File(url), url, attachment.getBytesArr(), isOutgoing, timestamp,
                                attachment.getFileName());
                    } catch (IOException e) {
                        e.printStackTrace();
                        System.out.println("IOException in loadChat");
                    }

                }
            }
        }
    }

    /**
     * Clears the current chat selection and disables input UI.
     * Call this when user deselects a chat in the main dashboard.
     */
    public void clearChatSelection() {
        this.currentChatId = null;
        this.receiverPhone = null;
        this.isGroupChat = false;
        this.currentUserId = null;

        contactName.setText("Select a chat");
        contactAvatarImage.setVisible(false);
        contactAvatar.setVisible(true);
        contactAvatar.setFill(Color.web("#5865F2"));
        contactStatus.setText("");
        messageContainer.getChildren().clear();
        messageContainer.getChildren().add(emptyState);
        emptyState.setVisible(true);
        emptyState.setManaged(true);

        setInputEnabled(false);
    }

    /**
     * Registers a listener for contact status updates to refresh the header in
     * real-time.
     */
    private void registerStatusListener() {
        statusListener = (contactPhone, newStatus) -> {
            // Update header if this is the current chat contact (private chats only)
            if (!isGroupChat && contactPhone != null && contactPhone.equals(receiverPhone)) {
                updateStatusDisplay(newStatus);
                System.out.println("Chat header updated: " + contactPhone + " is now " + newStatus);
            }
        };
        ClientConnectionImpl.getInstance().addStatusListener(statusListener);
    }

    /**
     * Updates the status display in the chat header.
     * Uses unified utility methods from ContactSelectCell for consistent colors.
     */
    private void updateStatusDisplay(UserStatus status) {
        String text = ContactSelectCell.getStatusText(status);
        String color = ContactSelectCell.getStatusColor(status);
        contactStatus.setText(text);
        contactStatus.setStyle("-fx-text-fill: " + color + ";");
    }

    private void loadChatImage(String imagePath, String name) {
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    receiverProfileImage = new Image(imageFile.toURI().toString());

                    receiverProfileImagePath = imagePath;

                    contactAvatarImage.setVisible(true);
                    contactAvatar.setVisible(false);

                    contactAvatarImage.setImage(receiverProfileImage);

                    // Disable preserve ratio to fill the circular area
                    contactAvatarImage.setPreserveRatio(false);

                    // Get the circle diameter from the userAvatar circle
                    double diameter = contactAvatar.getRadius() * 2.0;
                    contactAvatarImage.setFitWidth(diameter);
                    contactAvatarImage.setFitHeight(diameter);

                    // Center the image viewport to show the center of the image
                    double imageWidth = receiverProfileImage.getWidth();
                    double imageHeight = receiverProfileImage.getHeight();

                    if (imageWidth > 0 && imageHeight > 0) {
                        double aspectRatio = imageWidth / imageHeight;
                        double targetRatio = 1.0; // Square target

                        if (aspectRatio > targetRatio) {
                            // Image is wider - crop sides to center the content
                            double viewportWidth = imageHeight;
                            double xOffset = (imageWidth - viewportWidth) / 2.0;
                            contactAvatarImage.setViewport(
                                    new javafx.geometry.Rectangle2D(xOffset, 0, viewportWidth, imageHeight));
                        } else if (aspectRatio < targetRatio) {
                            // Image is taller - crop top/bottom to center the content
                            double viewportHeight = imageWidth;
                            double yOffset = (imageHeight - viewportHeight) / 2.0;
                            contactAvatarImage.setViewport(
                                    new javafx.geometry.Rectangle2D(0, yOffset, imageWidth, viewportHeight));
                        }
                        return;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        // Generate color from name for avatar
        String hexColor = "#" + Integer.toHexString(name.hashCode()).substring(0, 6);
        if (hexColor.length() < 7)
            hexColor = "#5865F2";

        contactAvatarImage.setVisible(false);
        contactAvatar.setVisible(true);
        contactAvatar.setFill(Color.web(hexColor));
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

    // ===== Helper methods for input locking =====

    /**
     * Enable or disable input-related controls (attach, input area, emoji, send).
     */
    private void setInputEnabled(boolean enabled) {
        btnAttach.setDisable(!enabled);
        messageInput.setDisable(!enabled);
        btnEmoji.setDisable(!enabled);
        btnSend.setDisable(!enabled);

        if (!enabled) {
            messageInput.clear();
            messageInput.setPromptText("Select a chat to start messaging");
        } else {
            messageInput.setPromptText("Type a message...");
        }
    }

    /**
     * Sets the callback to be invoked when a message is sent.
     * Used by MainDashboardController to update the chat list.
     */
    public void setOnMessageSentCallback(BiConsumer<Long, String> callback) {
        this.onMessageSentCallback = callback;
    }

    /**
     * Returns true if the current chat state allows sending messages / attachments.
     * For group chats only chatId is required; for private chats we require a
     * receiver phone.
     */
    private boolean canSendInCurrentChat() {
        if (currentChatId == null)
            return false;
        if (isGroupChat)
            return true;
        return receiverPhone != null && !receiverPhone.trim().isEmpty();
    }
}
