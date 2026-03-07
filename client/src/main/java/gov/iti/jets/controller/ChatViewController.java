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
import javafx.application.Platform;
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
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.media.MediaException;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.BiConsumer;

/**
 * Controller for the Chat Conversation View.
 * Handles message display and sending.
 */
public class ChatViewController implements Initializable {

    // Configuration constants
    private static final long MAX_FILE_SIZE_MB = 50;
    private static final int MAX_BUBBLE_WIDTH = 400;
    private static final int AUDIO_CONTAINER_WIDTH = 280;
    private static final int IMAGE_PREVIEW_WIDTH = 240;
    private static final int VIDEO_PREVIEW_WIDTH = 330;
    private static final int VIDEO_PREVIEW_HEIGHT = 280;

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

    // Media player tracking with proper cleanup
    private Map<Button, MediaPlayer> audioPlayers = new HashMap<>();
    private Set<Stage> openMediaStages = new HashSet<>();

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

    public void setOnMessageSentCallback(BiConsumer<Long, String> callback) {
        this.onMessageSentCallback = callback;
    }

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
            System.err.println("Failed to register message listener: " + e.getMessage());
            e.printStackTrace();
        }

        // Load logo
        loadApplicationLogo();
    }

    /**
     * Loads the application logo with proper error handling
     */
    private void loadApplicationLogo() {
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
            System.err.println("Could not load logo: " + e.getMessage());
        }
    }

    private void onIncomingMessage(BaseMessageDto msg) {
        if (msg == null)
            return;

        System.out.println("ChatView received msg: " + msg);
        System.out.println("Message from " + msg.getSenderName());
        if (currentChatId != null && currentChatId.equals(msg.getChatId())) {
            // Check if it's from the other person (not from us)
            if (msg.getSenderId() != null && !msg.getSenderId().equals(currentUserId)) {

                // CRITICAL FIX: Network callbacks run on network thread
                // Must use Platform.runLater for ALL UI updates
                Platform.runLater(() -> {
                    try {
                        String timestamp = formatTimestamp(msg.getSentAt());
                        String senderName = null;

                        if (isGroupChat) {
                            senderName = msg.getSenderName();
                            if (senderName == null) {
                                senderName = msg.getSenderPhone();
                            }
                        }

                        // Check if message has attachment
                        if (msg.getAttachmentDto() != null &&
                                msg.getAttachmentDto().getBytesArr() != null &&
                                msg.getAttachmentDto().getBytesArr().length > 0) {

                            AttachmentDto attachment = msg.getAttachmentDto();

                            try {
                                String url = FileUtil.saveFile(
                                        attachment.getBytesArr(),
                                        msg.getSenderId() + "\\Attachments",
                                        attachment.getFileName());

                                addAttachmentBubble(
                                        new File(url),
                                        url,
                                        attachment.getBytesArr(),
                                        false,
                                        timestamp,
                                        attachment.getFileName(),
                                        senderName);
                            } catch (IOException e) {
                                System.err.println("IOException in onIncomingMessage: " + e.getMessage());
                                e.printStackTrace();

                                // Show error in UI
                                addMessageBubble(
                                        "[Error: Could not load attachment]",
                                        false,
                                        timestamp,
                                        senderName);
                            }
                        } else {
                            // Text message only
                            if (msg.getContent() != null) {
                                addMessageBubble(msg.getContent(), false, timestamp, senderName);
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error processing incoming message: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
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
            if (newVal != null) {
                int lines = newVal.split("\n").length;
                messageInput.setPrefRowCount(Math.min(lines, 5));
            }
        });
    }

    private void addMessageBubble(String text, boolean isOutgoing, String timestamp) {
        addMessageBubble(text, isOutgoing, timestamp, null);
    }

    private void addMessageBubble(String text, boolean isOutgoing, String timestamp, String senderName) {
        if (text == null)
            return;

        // Create bubble container
        HBox bubbleContainer = new HBox();
        bubbleContainer.setAlignment(isOutgoing ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        // Create bubble
        VBox bubble = new VBox(4);
        bubble.getStyleClass().add(isOutgoing ? "chat-bubble-outgoing" : "chat-bubble-incoming");
        bubble.setMaxWidth(MAX_BUBBLE_WIDTH);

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
        Label timeLabel = new Label(timestamp != null ? timestamp : "");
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

        String text = messageInput.getText();
        if (text == null || text.trim().isEmpty()) {
            return;
        }

        text = text.trim();

        // 1. Optimistic UI update
        String timestampStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));
        addMessageBubble(text, true, timestampStr);
        messageInput.clear();

        // 2. Send to Server
        sendTextMessage(text);
    }

    /**
     * Extracted method to reduce duplication
     */
    private void sendTextMessage(String text) {
        try {
            if (isGroupChat) {
                sendGroupTextMessage(text);
            } else {
                sendPrivateTextMessage(text);
            }
        } catch (Exception e) {
            System.err.println("Failed to send message: " + e.getMessage());
            e.printStackTrace();
            Platform.runLater(() -> AlertUtils.showError("Send Failed", "Could not send message. Please try again."));
        }
    }

    private void sendGroupTextMessage(String text) throws Exception {
        GroupMessageDto groupMsgDto = new GroupMessageDto();
        groupMsgDto.setGroupChatId(currentChatId);
        groupMsgDto.setSenderId(currentUserId);
        groupMsgDto.setSenderPhone(UserSession.getInstance().getPhoneNumber());
        groupMsgDto.setContent(text);
        groupMsgDto.setSentAt(LocalDateTime.now());
        groupMsgDto.setSenderName(UserSession.getInstance().getDisplayName());
        groupMsgDto.setGroupName(contactName.getText());
        ConversationServiceGetter.getConversationService().sendGroupMessage(groupMsgDto);
        System.out.println("Group message sent to group " + currentChatId);

        // Update UI list
        if (onMessageSentCallback != null) {
            onMessageSentCallback.accept(currentChatId, "You: " + text);
        }
    }

    private void sendPrivateTextMessage(String text) throws Exception {
        PrivateMessageDto msgDto = new PrivateMessageDto();
        msgDto.setChatId(currentChatId);
        msgDto.setSenderId(currentUserId);
        msgDto.setReciverPhone(receiverPhone);
        msgDto.setSenderPhone(UserSession.getInstance().getPhoneNumber());
        msgDto.setContent(text);
        msgDto.setSentAt(LocalDateTime.now());
        msgDto.setSenderName(UserSession.getInstance().getDisplayName());
        ConversationServiceGetter.getConversationService().sendPrivateMessage(msgDto);
        System.out.println("Message sent to " + receiverPhone);

        // Update UI list
        if (onMessageSentCallback != null) {
            onMessageSentCallback.accept(currentChatId, "You: " + text);
        }
    }

    @FXML
    private void handleAttachment() {
        // Prevent attachment if no chat / receiver selected (extra guard)
        if (!canSendInCurrentChat()) {
            AlertUtils.showError("No chat selected", "Please select a chat or receiver before attaching files.");
            return;
        }

        // FIXED: Added null check for scene
        if (btnAttach.getScene() == null || btnAttach.getScene().getWindow() == null) {
            AlertUtils.showError("Error", "Cannot open file chooser at this time.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select File to Send");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("Videos", "*.mp4", "*.avi", "*.mov", "*.mkv"),
                new FileChooser.ExtensionFilter("Audio", "*.mp3", "*.wav", "*.m4a", "*.ogg"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx", "*.txt"));

        Stage stage = (Stage) btnAttach.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile == null)
            return;

        // FIXED: File size validation
        long fileSizeInMB = selectedFile.length() / (1024 * 1024);
        if (fileSizeInMB > MAX_FILE_SIZE_MB) {
            AlertUtils.showError("File Too Large",
                    String.format("File size is %d MB. Maximum allowed is %d MB.", fileSizeInMB, MAX_FILE_SIZE_MB));
            return;
        }

        processAttachment(selectedFile);
    }

    /**
     * Extracted method for attachment processing with video format validation
     */
    private void processAttachment(File selectedFile) {
        try {
            // Validate video format before sending
            String fileName = selectedFile.getName().toLowerCase();
            if (getAttachmentType(fileName) == AttachmentType.VIDEO) {
                if (!isReliableVideoFormat(fileName)) {
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Video Format Warning");
                    alert.setHeaderText("This video format may not play correctly");
                    alert.setContentText(
                            "For best compatibility, use MP4 format with H.264 video codec.\n\n" +
                                    "Supported formats: MP4, FLV, M4V\n" +
                                    "Less reliable: AVI, MOV, MKV, WebM\n\n" +
                                    "Do you want to send it anyway?");

                    ButtonType send = new ButtonType("Send Anyway");
                    ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
                    alert.getButtonTypes().setAll(send, cancel);

                    Optional<ButtonType> result = alert.showAndWait();
                    if (result.isEmpty() || result.get() != send) {
                        return;
                    }
                }
            }

            // Read bytes
            byte[] fileBytes = FileUtil.fileToBytes(selectedFile);
            if (fileBytes == null || fileBytes.length == 0) {
                AlertUtils.showError("File error", "Failed to read file.");
                return;
            }

            // Save locally to attachments folder
            String savedPath = FileUtil.saveFile(
                    fileBytes, "attachments", selectedFile.getName());

            // Build attachment DTO
            AttachmentDto attachmentDto = createAttachmentDto(selectedFile, fileBytes);

            // Send to server
            sendAttachmentMessage(attachmentDto);

            // Add preview bubble to chat (outgoing)
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));
            addAttachmentBubble(selectedFile, savedPath, fileBytes, true, timestamp, selectedFile.getName(), null);

        } catch (Exception e) {
            System.err.println("Error attaching file: " + e.getMessage());
            e.printStackTrace();
            AlertUtils.showError("File Error", "Error while attaching file: " + e.getMessage());
        }
    }

    private AttachmentDto createAttachmentDto(File selectedFile, byte[] fileBytes) {
        String fileExtension = "";
        String fileName = selectedFile.getName();
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            fileExtension = fileName.substring(lastDotIndex + 1);
        }

        return new AttachmentDto(
                currentUserId,
                fileName,
                "file/" + fileExtension,
                fileBytes);
    }

    private void sendAttachmentMessage(AttachmentDto attachmentDto) throws Exception {
        if (isGroupChat) {
            sendGroupAttachment(attachmentDto);
        } else {
            sendPrivateAttachment(attachmentDto);
        }
    }

    private void sendGroupAttachment(AttachmentDto attachmentDto) throws Exception {
        GroupMessageDto msgDto = new GroupMessageDto();
        msgDto.setGroupChatId(currentChatId);
        msgDto.setSenderId(currentUserId);
        msgDto.setAttachmentDto(attachmentDto);
        msgDto.setSenderPhone(UserSession.getInstance().getPhoneNumber());
        msgDto.setSentAt(LocalDateTime.now());
        msgDto.setSenderName(UserSession.getInstance().getDisplayName());
        msgDto.setGroupName(contactName.getText());
        ConversationServiceGetter.getConversationService().sendGroupMessage(msgDto);
        System.out.println("Message with attachment sent to group");

        // Update UI list
        if (onMessageSentCallback != null) {
            onMessageSentCallback.accept(currentChatId, "You: 📎 " + attachmentDto.getFileName());
        }
    }

    private void sendPrivateAttachment(AttachmentDto attachmentDto) throws Exception {
        PrivateMessageDto msgDto = new PrivateMessageDto();
        msgDto.setChatId(currentChatId);
        msgDto.setSenderId(currentUserId);
        msgDto.setReciverPhone(receiverPhone);
        msgDto.setAttachmentDto(attachmentDto);
        msgDto.setSenderPhone(UserSession.getInstance().getPhoneNumber());
        msgDto.setSentAt(LocalDateTime.now());
        msgDto.setSenderName(UserSession.getInstance().getDisplayName());
        ConversationServiceGetter.getConversationService().sendPrivateMessage(msgDto);
        System.out.println("Message with attachment sent to " + receiverPhone);

        // Update UI list
        if (onMessageSentCallback != null) {
            onMessageSentCallback.accept(currentChatId, "You: 📎 " + attachmentDto.getFileName());
        }
    }

    private void addAttachmentBubble(File selectedFile, String savedPath, byte[] fileBytes, boolean isOutgoing,
            String timestamp, String fileName) {
        addAttachmentBubble(selectedFile, savedPath, fileBytes, isOutgoing, timestamp, fileName, null);
    }

    private void addAttachmentBubble(File selectedFile, String savedPath, byte[] fileBytes, boolean isOutgoing,
            String timestamp, String fileName, String senderName) {
        if (fileName == null)
            return;

        HBox bubbleContainer = new HBox();
        bubbleContainer.setAlignment(isOutgoing ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        VBox bubble = new VBox(6);
        bubble.getStyleClass().add(isOutgoing ? "chat-bubble-outgoing" : "chat-bubble-incoming");
        bubble.setMaxWidth(MAX_BUBBLE_WIDTH);

        // Sender Name (for group chats, incoming messages)
        if (senderName != null && !isOutgoing) {
            Label nameLabel = new Label(senderName);
            nameLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1f1f1f;");
            bubble.getChildren().add(nameLabel);
        }

        // Determine file type
        String nameLower = fileName.toLowerCase();
        AttachmentType type = getAttachmentType(nameLower);

        switch (type) {
            case IMAGE:
                addImagePreview(bubble, selectedFile, savedPath, isOutgoing);
                break;
            case VIDEO:
                addVideoPreview(bubble, savedPath, isOutgoing);
                break;
            case AUDIO:
                addAudioPreview(bubble, savedPath, fileName, isOutgoing);
                break;
            default:
                addDocumentPreview(bubble, savedPath, fileName, fileBytes);
                break;
        }

        // Timestamp
        Label timeLabel = new Label(timestamp != null ? timestamp : "");
        timeLabel.getStyleClass().add("message-timestamp");
        if (isOutgoing)
            timeLabel.getStyleClass().add("message-timestamp-outgoing");
        bubble.getChildren().add(timeLabel);

        bubbleContainer.getChildren().add(bubble);
        messageContainer.getChildren().add(bubbleContainer);

        scrollToBottom();
    }

    private enum AttachmentType {
        IMAGE, VIDEO, AUDIO, DOCUMENT
    }

    private AttachmentType getAttachmentType(String filenameLower) {
        if (filenameLower.endsWith(".png") || filenameLower.endsWith(".jpg") ||
                filenameLower.endsWith(".jpeg") || filenameLower.endsWith(".gif") ||
                filenameLower.endsWith(".bmp") || filenameLower.endsWith(".webp")) {
            return AttachmentType.IMAGE;
        } else if (filenameLower.endsWith(".mp4") || filenameLower.endsWith(".avi") ||
                filenameLower.endsWith(".mov") || filenameLower.endsWith(".mkv") ||
                filenameLower.endsWith(".webm") || filenameLower.endsWith(".flv") ||
                filenameLower.endsWith(".m4v")) {
            return AttachmentType.VIDEO;
        } else if (filenameLower.endsWith(".mp3") || filenameLower.endsWith(".wav") ||
                filenameLower.endsWith(".m4a") || filenameLower.endsWith(".ogg") ||
                filenameLower.endsWith(".aac") || filenameLower.endsWith(".flac")) {
            return AttachmentType.AUDIO;
        } else {
            return AttachmentType.DOCUMENT;
        }
    }

    /**
     * Check if video format is reliably supported by JavaFX
     */
    private boolean isReliableVideoFormat(String fileNameLower) {
        return fileNameLower.endsWith(".mp4") ||
                fileNameLower.endsWith(".flv") ||
                fileNameLower.endsWith(".m4v");
        // Note: AVI, MOV, MKV, WebM support varies by platform and installed codecs
    }

    // ===== IMAGE PREVIEW =====
    private void addImagePreview(VBox bubble, File selectedFile, String savedPath, boolean isOutgoing) {
        try {
            String imageUri = savedPath != null ? new File(savedPath).toURI().toString()
                    : selectedFile.toURI().toString();
            Image img = new Image(imageUri, IMAGE_PREVIEW_WIDTH, 0, true, true);
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitWidth(IMAGE_PREVIEW_WIDTH);
            iv.setSmooth(true);
            iv.setCache(true);
            iv.setStyle("-fx-cursor: hand;");

            // Click to view full size
            iv.setOnMouseClicked(ev -> {
                openImageViewer(savedPath != null ? savedPath : selectedFile.getAbsolutePath());
            });

            bubble.getChildren().add(iv);
        } catch (Exception ex) {
            System.err.println("Failed to load image preview: " + ex.getMessage());
            ex.printStackTrace();
            // Fallback
            Hyperlink link = new Hyperlink("📎 " + selectedFile.getName());
            link.setOnAction(
                    ev -> openFileWithSystemApp(savedPath != null ? savedPath : selectedFile.getAbsolutePath()));
            bubble.getChildren().add(link);
        }
    }

    // ===== VIDEO PREVIEW =====
    private void addVideoPreview(VBox bubble, String videoPath, boolean isOutgoing) {
        try {
            File videoFile = new File(videoPath);
            if (!videoFile.exists()) {
                addFallbackLink(bubble, videoPath, "📹 Video");
                return;
            }

            // Try to create inline video player
            try {
                addInlineVideoPlayer(bubble, videoPath, videoFile, isOutgoing);
            } catch (Exception e) {
                // If inline player fails, add clickable thumbnail
                System.err.println("Failed to create inline video player: " + e.getMessage());
                addVideoThumbnailFallback(bubble, videoPath, videoFile);
            }

        } catch (Exception ex) {
            System.err.println("Failed to create video preview: " + ex.getMessage());
            ex.printStackTrace();
            addFallbackLink(bubble, videoPath, "📹 Video");
        }
    }

    /**
     * Adds an inline video player directly in the chat bubble
     */
    private void addInlineVideoPlayer(VBox bubble, String videoPath, File videoFile, boolean isOutgoing) {
        String mediaUri = videoFile.toURI().toString();
        Media media = new Media(mediaUri);
        MediaPlayer player = new MediaPlayer(media);

        // Container for video player
        VBox videoContainer = new VBox(4);
        videoContainer.setStyle("-fx-background-color: #000000; -fx-background-radius: 8px;");
        videoContainer.setMaxWidth(VIDEO_PREVIEW_WIDTH);

        // MediaView for video display
        MediaView mediaView = new MediaView(player);
        mediaView.setPreserveRatio(true);
        mediaView.setFitWidth(VIDEO_PREVIEW_WIDTH);

        // Initially hidden until ready
        StackPane videoViewContainer = new StackPane();
        videoViewContainer.setPrefSize(VIDEO_PREVIEW_WIDTH, VIDEO_PREVIEW_HEIGHT);
        videoViewContainer.setStyle("-fx-background-color: #000000;");
        videoViewContainer.getChildren().add(mediaView);

        // Play/Pause overlay button
        Circle playCircle = new Circle(25);
        playCircle.setFill(Color.rgb(255, 255, 255, 0.85));
        playCircle.setStroke(Color.rgb(0, 0, 0, 0.3));
        playCircle.setStrokeWidth(2);

        javafx.scene.shape.Polygon playTriangle = new javafx.scene.shape.Polygon();
        playTriangle.getPoints().addAll(-6.0, -10.0, -6.0, 10.0, 10.0, 0.0);
        playTriangle.setFill(Color.rgb(0, 120, 215));

        StackPane playOverlay = new StackPane(playCircle, playTriangle);
        playOverlay.setStyle("-fx-cursor: hand;");
        playOverlay.setVisible(true); // Show initially

        videoViewContainer.getChildren().add(playOverlay);

        // Simple controls
        HBox controls = new HBox(8);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setStyle("-fx-padding: 6px; -fx-background-color: rgba(0,0,0,0.7);");

        Button playPauseBtn = new Button("▶");
        playPauseBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 4px 8px;");

        Label timeLabel = new Label("0:00");
        timeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 11px;");

        Button openExternalBtn = new Button("🖥");
        openExternalBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                "-fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 4px 8px;");
        openExternalBtn.setOnAction(e -> openFileWithSystemApp(videoPath));

        controls.getChildren().addAll(playPauseBtn, timeLabel, openExternalBtn);

        videoContainer.getChildren().addAll(videoViewContainer, controls);

        // Track if video loaded successfully
        final boolean[] videoLoadedSuccessfully = { false };

        // Error handling - fallback to system player
        player.setOnError(() -> {
            Platform.runLater(() -> {
                MediaException error = player.getError();
                System.err.println("Inline video error: " + (error != null ? error.getMessage() : "Unknown"));

                // Remove video player and show system player button
                bubble.getChildren().remove(videoContainer);
                addVideoThumbnailFallback(bubble, videoPath, videoFile);

                // Cleanup
                try {
                    player.dispose();
                } catch (Exception e) {
                    // Ignore
                }
            });
        });

        player.setOnReady(() -> {
            Platform.runLater(() -> {
                try {
                    Duration total = player.getTotalDuration();
                    double videoWidth = media.getWidth();
                    double videoHeight = media.getHeight();

                    // Check if video has valid dimensions
                    if (videoWidth <= 0 || videoHeight <= 0) {
                        System.err.println("No video track - falling back to system player");
                        player.dispose();
                        bubble.getChildren().remove(videoContainer);
                        addVideoThumbnailFallback(bubble, videoPath, videoFile);
                        return;
                    }

                    videoLoadedSuccessfully[0] = true;

                    // Adjust height based on aspect ratio
                    double aspectRatio = videoWidth / videoHeight;
                    double height = VIDEO_PREVIEW_WIDTH / aspectRatio;
                    height = Math.min(height, VIDEO_PREVIEW_HEIGHT);

                    videoViewContainer.setPrefHeight(height);
                    mediaView.setFitHeight(height);

                    if (total != null) {
                        timeLabel.setText(formatDuration(total));
                    }

                } catch (Exception e) {
                    System.err.println("Error in video onReady: " + e.getMessage());
                }
            });
        });

        // Play/Pause toggle
        Runnable togglePlayPause = () -> {
            try {
                if (player.getStatus() == MediaPlayer.Status.PLAYING) {
                    player.pause();
                    playPauseBtn.setText("▶");
                    playOverlay.setVisible(true);
                } else {
                    player.play();
                    playPauseBtn.setText("⏸");
                    playOverlay.setVisible(false);
                }
            } catch (Exception e) {
                System.err.println("Error toggling video playback: " + e.getMessage());
            }
        };

        playPauseBtn.setOnAction(e -> togglePlayPause.run());
        playOverlay.setOnMouseClicked(e -> togglePlayPause.run());

        // Update time during playback
        player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            Platform.runLater(() -> {
                if (newTime != null) {
                    timeLabel.setText(formatDuration(newTime));
                }
            });
        });

        // Reset on end
        player.setOnEndOfMedia(() -> {
            Platform.runLater(() -> {
                player.seek(Duration.ZERO);
                player.pause();
                playPauseBtn.setText("▶");
                playOverlay.setVisible(true);
                Duration total = player.getTotalDuration();
                if (total != null) {
                    timeLabel.setText(formatDuration(total));
                }
            });
        });

        bubble.getChildren().add(videoContainer);

        // Track player for cleanup
        // Note: We don't add to audioPlayers map since this has different cleanup needs
    }

    /**
     * Adds a simple clickable thumbnail that opens system player
     */
    private void addVideoThumbnailFallback(VBox bubble, String videoPath, File videoFile) {
        StackPane videoPreview = new StackPane();
        videoPreview.setPrefSize(VIDEO_PREVIEW_WIDTH - 150, VIDEO_PREVIEW_HEIGHT - 100);
        videoPreview.setMaxSize(VIDEO_PREVIEW_WIDTH - 150, VIDEO_PREVIEW_HEIGHT - 100);
        videoPreview.setStyle("-fx-background-color: #000000; -fx-cursor: hand; -fx-background-radius: 8px;");

        // Background rectangle
        Rectangle bgRect = new Rectangle(VIDEO_PREVIEW_WIDTH - 150, VIDEO_PREVIEW_HEIGHT - 100);
        bgRect.setFill(Color.SLATEGRAY);
        bgRect.setArcWidth(8);
        bgRect.setArcHeight(8);

        // Play button circle
        Circle playCircle = new Circle(30);
        playCircle.setFill(Color.rgb(255, 255, 255, 0.9));
        playCircle.setStroke(Color.rgb(0, 0, 0, 0.3));
        playCircle.setStrokeWidth(2);

        // Play triangle
        javafx.scene.shape.Polygon playTriangle = new javafx.scene.shape.Polygon();
        playTriangle.getPoints().addAll(-8.0, -12.0, -8.0, 12.0, 12.0, 0.0);
        playTriangle.setFill(Color.rgb(0, 120, 215));

        StackPane playButton = new StackPane(playCircle, playTriangle);

        // Label indicating external player
        Label externalLabel = new Label("Open in player");
        externalLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10px; " +
                "-fx-background-color: rgba(0,0,0,0.7); -fx-padding: 2px 6px; " +
                "-fx-background-radius: 4px;");

        StackPane.setAlignment(externalLabel, Pos.TOP_RIGHT);
        StackPane.setMargin(externalLabel, new javafx.geometry.Insets(8, 8, 0, 0));

        videoPreview.getChildren().addAll(bgRect, playButton, externalLabel);

        // Click to open in system player
        videoPreview.setOnMouseClicked(ev -> {
            openFileWithSystemApp(videoPath);
        });

        bubble.getChildren().add(videoPreview);
    }

    // ===== AUDIO PREVIEW (WhatsApp-style) =====
    private void addAudioPreview(VBox bubble, String audioPath, String fileName, boolean isOutgoing) {
        if (audioPath == null || fileName == null) {
            addFallbackLink(bubble, audioPath, "🎵 Audio");
            return;
        }

        try {
            File audioFile = new File(audioPath);
            if (!audioFile.exists()) {
                addFallbackLink(bubble, audioPath, "🎵 " + fileName);
                return;
            }

            Media media = new Media(audioFile.toURI().toString());
            MediaPlayer player = new MediaPlayer(media);

            // Container for audio player UI
            HBox audioContainer = new HBox(8);
            audioContainer.setAlignment(Pos.CENTER_LEFT);
            audioContainer.setStyle("-fx-padding: 8px; -fx-background-color: " +
                    (isOutgoing ? "rgba(0,0,0,0.1)" : "rgba(255,255,255,0.1)") +
                    "; -fx-background-radius: 12px;");
            audioContainer.setPrefWidth(AUDIO_CONTAINER_WIDTH);

            // Play/Pause button
            Button playButton = new Button("▶");
            playButton.setStyle("-fx-background-color: #0078d4; -fx-text-fill: white; " +
                    "-fx-background-radius: 50%; -fx-min-width: 36px; -fx-min-height: 36px; " +
                    "-fx-max-width: 36px; -fx-max-height: 36px; " +
                    "-fx-font-size: 14px; -fx-cursor: hand;");

            // Waveform visualization (simplified bars)
            HBox waveform = createWaveform(isOutgoing);
            waveform.setStyle("-fx-spacing: 2px;");

            // Duration label
            Label durationLabel = new Label("0:00");
            durationLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " +
                    (isOutgoing ? "#ffffff" : "#666666") + ";");

            audioContainer.getChildren().addAll(playButton, waveform, durationLabel);

            // Track current players
            audioPlayers.put(playButton, player);

            // FIXED: Added null check for duration
            player.setOnReady(() -> {
                Platform.runLater(() -> {
                    Duration total = player.getTotalDuration();
                    if (total != null) {
                        durationLabel.setText(formatDuration(total));
                    } else {
                        durationLabel.setText("--:--");
                    }
                });
            });

            // Play/Pause logic
            playButton.setOnAction(e -> {
                try {
                    if (player.getStatus() == MediaPlayer.Status.PLAYING) {
                        player.pause();
                        playButton.setText("▶");
                    } else {
                        // Stop other audio players
                        stopAllAudioPlayers(playButton);
                        player.play();
                        playButton.setText("⏸");
                    }
                } catch (Exception ex) {
                    System.err.println("Error playing audio: " + ex.getMessage());
                }
            });

            // Update duration label during playback
            player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                Platform.runLater(() -> {
                    if (newTime != null) {
                        durationLabel.setText(formatDuration(newTime));
                    }
                });
            });

            // FIXED: Cleanup when finished
            player.setOnEndOfMedia(() -> {
                Platform.runLater(() -> {
                    player.stop();
                    player.seek(Duration.ZERO);
                    playButton.setText("▶");
                    Duration total = player.getTotalDuration();
                    if (total != null) {
                        durationLabel.setText(formatDuration(total));
                    }

                    // Clean up player from map
                    audioPlayers.remove(playButton);
                    try {
                        player.dispose();
                    } catch (Exception e) {
                        System.err.println("Error disposing audio player: " + e.getMessage());
                    }
                });
            });

            // Error handling
            player.setOnError(() -> {
                Platform.runLater(() -> {
                    System.err.println("Audio player error: " +
                            (player.getError() != null ? player.getError().getMessage() : "Unknown"));
                    playButton.setDisable(true);
                    durationLabel.setText("Error");
                });
            });

            bubble.getChildren().add(audioContainer);

        } catch (Exception ex) {
            System.err.println("Failed to create audio preview: " + ex.getMessage());
            ex.printStackTrace();
            addFallbackLink(bubble, audioPath, "🎵 " + fileName);
        }
    }

    // ===== DOCUMENT PREVIEW =====
    private void addDocumentPreview(VBox bubble, String filePath, String fileName, byte[] fileBytes) {
        if (fileName == null)
            return;

        HBox fileRow = new HBox(8);
        fileRow.setAlignment(Pos.CENTER_LEFT);
        fileRow.setStyle("-fx-padding: 8px; -fx-background-color: rgba(0, 0, 0, 0.05); " +
                "-fx-background-radius: 8px; -fx-cursor: hand;");

        // Get file icon based on extension
        String icon = getFileIcon(fileName);
        Label fileIcon = new Label(icon);
        fileIcon.setStyle("-fx-font-size: 24px;");

        // File info container
        VBox fileInfo = new VBox(2);

        Label fileNameLabel = new Label(fileName);
        fileNameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");
        fileNameLabel.setWrapText(false);
        fileNameLabel.setMaxWidth(200);

        // File size and type
        long sizeKb = fileBytes == null ? -1 : (fileBytes.length / 1024);
        String fileType = getFileType(fileName);
        String sizeInfo = "";
        if (sizeKb >= 1024) {
            sizeInfo = String.format("%.1f MB", sizeKb / 1024.0);
        } else if (sizeKb >= 0) {
            sizeInfo = sizeKb + " KB";
        }

        Label fileDetails = new Label(fileType + (sizeInfo.isEmpty() ? "" : " • " + sizeInfo));
        fileDetails.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        fileInfo.getChildren().addAll(fileNameLabel, fileDetails);

        // Download/Open icon
        Label actionIcon = new Label("📥");
        actionIcon.setStyle("-fx-font-size: 20px;");

        fileRow.getChildren().addAll(fileIcon, fileInfo, actionIcon);

        // Click handler to open file
        fileRow.setOnMouseClicked(ev -> {
            if (filePath != null) {
                openFileWithSystemApp(filePath);
            }
        });

        // Hover effect
        fileRow.setOnMouseEntered(ev -> {
            fileRow.setStyle("-fx-padding: 8px; -fx-background-color: rgba(0, 120, 215, 0.1); " +
                    "-fx-background-radius: 8px; -fx-cursor: hand;");
        });

        fileRow.setOnMouseExited(ev -> {
            fileRow.setStyle("-fx-padding: 8px; -fx-background-color: rgba(0, 0, 0, 0.05); " +
                    "-fx-background-radius: 8px; -fx-cursor: hand;");
        });

        bubble.getChildren().add(fileRow);
    }

    /**
     * Returns an emoji icon for the file type
     */
    private String getFileIcon(String fileName) {
        String lower = fileName.toLowerCase();

        // Documents
        if (lower.endsWith(".pdf"))
            return "📄";
        if (lower.endsWith(".doc") || lower.endsWith(".docx"))
            return "📝";
        if (lower.endsWith(".txt"))
            return "📃";
        if (lower.endsWith(".rtf"))
            return "📄";

        // Spreadsheets
        if (lower.endsWith(".xls") || lower.endsWith(".xlsx"))
            return "📊";
        if (lower.endsWith(".csv"))
            return "📊";

        // Presentations
        if (lower.endsWith(".ppt") || lower.endsWith(".pptx"))
            return "📊";

        // Archives
        if (lower.endsWith(".zip") || lower.endsWith(".rar") ||
                lower.endsWith(".7z") || lower.endsWith(".tar") ||
                lower.endsWith(".gz"))
            return "🗜️";

        // Code files
        if (lower.endsWith(".java") || lower.endsWith(".py") ||
                lower.endsWith(".js") || lower.endsWith(".cpp") ||
                lower.endsWith(".c") || lower.endsWith(".html") ||
                lower.endsWith(".css") || lower.endsWith(".xml") ||
                lower.endsWith(".json"))
            return "💻";

        // Executable
        if (lower.endsWith(".exe") || lower.endsWith(".msi") ||
                lower.endsWith(".app") || lower.endsWith(".dmg"))
            return "⚙️";

        // Default
        return "📎";
    }

    /**
     * Returns a human-readable file type description
     */
    private String getFileType(String fileName) {
        String lower = fileName.toLowerCase();

        // Documents
        if (lower.endsWith(".pdf"))
            return "PDF Document";
        if (lower.endsWith(".doc"))
            return "Word Document";
        if (lower.endsWith(".docx"))
            return "Word Document";
        if (lower.endsWith(".txt"))
            return "Text File";
        if (lower.endsWith(".rtf"))
            return "Rich Text";

        // Spreadsheets
        if (lower.endsWith(".xls"))
            return "Excel Spreadsheet";
        if (lower.endsWith(".xlsx"))
            return "Excel Spreadsheet";
        if (lower.endsWith(".csv"))
            return "CSV File";

        // Presentations
        if (lower.endsWith(".ppt"))
            return "PowerPoint";
        if (lower.endsWith(".pptx"))
            return "PowerPoint";

        // Archives
        if (lower.endsWith(".zip"))
            return "ZIP Archive";
        if (lower.endsWith(".rar"))
            return "RAR Archive";
        if (lower.endsWith(".7z"))
            return "7-Zip Archive";
        if (lower.endsWith(".tar"))
            return "TAR Archive";
        if (lower.endsWith(".gz"))
            return "GZ Archive";

        // Code files
        if (lower.endsWith(".java"))
            return "Java Source";
        if (lower.endsWith(".py"))
            return "Python Script";
        if (lower.endsWith(".js"))
            return "JavaScript";
        if (lower.endsWith(".cpp") || lower.endsWith(".c"))
            return "C/C++ Source";
        if (lower.endsWith(".html"))
            return "HTML Document";
        if (lower.endsWith(".css"))
            return "Stylesheet";
        if (lower.endsWith(".xml"))
            return "XML File";
        if (lower.endsWith(".json"))
            return "JSON File";

        // Executable
        if (lower.endsWith(".exe"))
            return "Executable";
        if (lower.endsWith(".msi"))
            return "Installer";
        if (lower.endsWith(".app"))
            return "Application";
        if (lower.endsWith(".dmg"))
            return "Disk Image";

        // Get extension as fallback
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fileName.length() - 1) {
            String ext = fileName.substring(lastDot + 1).toUpperCase();
            return ext + " File";
        }

        return "File";
    }

    // ===== HELPER METHODS FOR MEDIA =====

    private void openImageViewer(String imagePath) {
        if (imagePath == null)
            return;

        try {
            Stage viewerStage = new Stage();
            viewerStage.setTitle("Image Viewer");

            Image image = new Image(new File(imagePath).toURI().toString());
            ImageView imageView = new ImageView(image);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(800);
            imageView.setFitHeight(600);

            StackPane root = new StackPane(imageView);
            root.setStyle("-fx-background-color: #000000;");

            Scene scene = new Scene(root, 800, 600);
            viewerStage.setScene(scene);

            setSafeStageOwner(viewerStage);
            openMediaStages.add(viewerStage);

            viewerStage.setOnCloseRequest(e -> openMediaStages.remove(viewerStage));

            viewerStage.show();
        } catch (Exception e) {
            System.err.println("Failed to open image viewer: " + e.getMessage());
            e.printStackTrace();
            openFileWithSystemApp(imagePath);
        }
    }

    /**
     * Safely sets stage owner with proper error handling
     */
    private void setSafeStageOwner(Stage stage) {
        try {
            if (messageScrollPane != null &&
                    messageScrollPane.getScene() != null &&
                    messageScrollPane.getScene().getWindow() != null) {
                stage.initOwner(messageScrollPane.getScene().getWindow());
            }
        } catch (Exception e) {
            System.err.println("Could not set stage owner: " + e.getMessage());
            // Stage will still work, just not modal
        }
    }

    private void stopAllAudioPlayers(Button exceptButton) {
        for (Map.Entry<Button, MediaPlayer> entry : new HashMap<>(audioPlayers).entrySet()) {
            if (entry.getKey() != exceptButton) {
                MediaPlayer player = entry.getValue();
                try {
                    if (player.getStatus() == MediaPlayer.Status.PLAYING) {
                        player.pause();
                        entry.getKey().setText("▶");
                    }
                } catch (Exception e) {
                    System.err.println("Error stopping audio player: " + e.getMessage());
                }
            }
        }
    }

    private HBox createWaveform(boolean isOutgoing) {
        HBox waveform = new HBox(2);
        waveform.setAlignment(Pos.CENTER);

        // Create 20 bars with varying heights for visual effect
        int[] heights = { 8, 12, 10, 14, 9, 16, 11, 13, 10, 15, 12, 14, 9, 11, 13, 10, 12, 14, 11, 9 };
        String barColor = isOutgoing ? "#ffffff" : "#007ad4";

        for (int height : heights) {
            Rectangle bar = new Rectangle(2, height);
            bar.setFill(Color.web(barColor));
            bar.setArcWidth(2);
            bar.setArcHeight(2);
            waveform.getChildren().add(bar);
        }

        return waveform;
    }

    /**
     * Opens a file with the system's default application
     * Multiple fallback mechanisms for cross-platform compatibility
     */
    private void openFileWithSystemApp(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            AlertUtils.showError("Error", "File path is invalid.");
            return;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            AlertUtils.showError("File Not Found",
                    "The file could not be found. It may have been moved or deleted.");
            return;
        }

        try {
            // Method 1: Try Java Desktop API (works on most platforms)
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop desktop = java.awt.Desktop.getDesktop();

                if (desktop.isSupported(java.awt.Desktop.Action.OPEN)) {
                    desktop.open(file);
                    System.out.println("Opened file using Desktop API: " + filePath);
                    return;
                }
            }

            // Method 2: Platform-specific commands as fallback
            String os = System.getProperty("os.name").toLowerCase();
            Runtime runtime = Runtime.getRuntime();

            if (os.contains("win")) {
                // Windows
                runtime.exec(new String[] { "cmd", "/c", "start", "\"\"", file.getAbsolutePath() });
                System.out.println("Opened file using Windows command: " + filePath);
            } else if (os.contains("mac")) {
                // macOS
                runtime.exec(new String[] { "open", file.getAbsolutePath() });
                System.out.println("Opened file using macOS command: " + filePath);
            } else if (os.contains("nix") || os.contains("nux")) {
                // Linux/Unix
                runtime.exec(new String[] { "xdg-open", file.getAbsolutePath() });
                System.out.println("Opened file using Linux command: " + filePath);
            } else {
                throw new IOException("Unsupported operating system: " + os);
            }

        } catch (IOException e) {
            System.err.println("Failed to open file: " + e.getMessage());
            e.printStackTrace();

            // Provide helpful error message
            String fileName = file.getName();
            String extension = "";
            int lastDot = fileName.lastIndexOf('.');
            if (lastDot > 0) {
                extension = fileName.substring(lastDot);
            }

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Cannot Open File");
            alert.setHeaderText("Unable to open " + fileName);
            alert.setContentText(
                    "No application is associated with this file type (" + extension + ").\n\n" +
                            "File location: " + filePath + "\n\n" +
                            "You may need to install an application that can open this file type.");

            // Add button to open file location
            ButtonType openFolderBtn = new ButtonType("Open File Location");
            ButtonType okBtn = new ButtonType("OK", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(openFolderBtn, okBtn);

            alert.showAndWait().ifPresent(response -> {
                if (response == openFolderBtn) {
                    try {
                        // Open the folder containing the file
                        File parentDir = file.getParentFile();
                        if (parentDir != null && parentDir.exists()) {
                            openFolder(parentDir.getAbsolutePath());
                        }
                    } catch (Exception ex) {
                        System.err.println("Failed to open folder: " + ex.getMessage());
                        ex.printStackTrace();
                        AlertUtils.showError("Error", "Could not open file location.");
                    }
                }
            });
        } catch (Exception e) {
            System.err.println("Unexpected error opening file: " + e.getMessage());
            e.printStackTrace();
            AlertUtils.showError("Error", "An unexpected error occurred while opening the file.");
        }
    }

    /**
     * Opens a folder/directory in the system file explorer
     */
    private void openFolder(String folderPath) throws IOException {
        File folder = new File(folderPath);

        if (!folder.exists() || !folder.isDirectory()) {
            throw new IOException("Folder does not exist: " + folderPath);
        }

        try {
            // Try Desktop API
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop desktop = java.awt.Desktop.getDesktop();
                if (desktop.isSupported(java.awt.Desktop.Action.OPEN)) {
                    desktop.open(folder);
                    return;
                }
            }

            // Platform-specific commands
            String os = System.getProperty("os.name").toLowerCase();
            Runtime runtime = Runtime.getRuntime();

            if (os.contains("win")) {
                // Windows - opens in Explorer
                runtime.exec(new String[] { "explorer", folderPath });
            } else if (os.contains("mac")) {
                // macOS - opens in Finder
                runtime.exec(new String[] { "open", folderPath });
            } else if (os.contains("nix") || os.contains("nux")) {
                // Linux - opens in file manager
                runtime.exec(new String[] { "xdg-open", folderPath });
            } else {
                throw new IOException("Unsupported operating system");
            }
        } catch (IOException e) {
            throw e;
        }
    }

    private void addFallbackLink(VBox bubble, String filePath, String displayText) {
        Hyperlink link = new Hyperlink(displayText);
        link.setOnAction(ev -> {
            if (filePath != null) {
                openFileWithSystemApp(filePath);
            }
        });
        bubble.getChildren().add(link);
    }

    private String formatDuration(Duration duration) {
        if (duration == null)
            return "0:00";
        int minutes = (int) duration.toMinutes();
        int seconds = (int) (duration.toSeconds() % 60);
        return String.format("%d:%02d", minutes, seconds);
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
        if (btnMore.getScene() != null) {
            moreOptionsMenu.show(btnMore,
                    btnMore.localToScreen(btnMore.getBoundsInLocal()).getMinX(),
                    btnMore.localToScreen(btnMore.getBoundsInLocal()).getMaxY());
        }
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
            setSafeStageOwner(stage);
            stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            stage.setResizable(false);

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            System.err.println("Failed to open profile view: " + e.getMessage());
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
                // Dispose all media players
                stopAndDisposeAllMedia();

                messageContainer.getChildren().clear();
                emptyState.setVisible(true);
                emptyState.setManaged(true);
                messageContainer.getChildren().add(emptyState);
            }
        });
    }

    /**
     * FIXED: Comprehensive media cleanup with proper error handling
     */
    private void stopAndDisposeAllMedia() {
        // Stop and dispose all audio players
        for (Map.Entry<Button, MediaPlayer> entry : new HashMap<>(audioPlayers).entrySet()) {
            try {
                MediaPlayer player = entry.getValue();
                if (player != null) {
                    player.stop();
                    player.dispose();
                }
            } catch (Exception e) {
                System.err.println("Error disposing audio player: " + e.getMessage());
            }
        }
        audioPlayers.clear();

        // Close all open media stages
        for (Stage stage : new HashSet<>(openMediaStages)) {
            try {
                if (stage != null && stage.isShowing()) {
                    stage.close();
                }
            } catch (Exception e) {
                System.err.println("Error closing media stage: " + e.getMessage());
            }
        }
        openMediaStages.clear();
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
        // Stop all media from previous chat
        stopAndDisposeAllMedia();

        this.currentChatId = chatId;
        this.isGroupChat = isGroup;
        this.currentUserId = userId;
        this.receiverPhone = receiverPhone;
        this.receiverBio = bio;

        // Enable/disable input according to whether the chat is valid
        boolean canSend = canSendInCurrentChat();
        setInputEnabled(canSend);

        UserSession.getInstance().setCurrentOpenedChat(chatId);

        if (name != null) {
            contactName.setText(name);
        }
        updateStatusDisplay(status);
        loadChatImage(imagePath, name != null ? name : "");

        messageContainer.getChildren().clear();

        if (messages == null || messages.isEmpty()) {
            emptyState.setVisible(true);
            emptyState.setManaged(true);
        } else {
            emptyState.setVisible(false);
            emptyState.setManaged(false);
            loadMessages(messages, userId, isGroup);
        }
    }

    /**
     * Extracted method for loading messages
     */
    private void loadMessages(List<? extends BaseMessageDto> messages, Long userId, boolean isGroup) {
        for (BaseMessageDto msg : messages) {
            if (msg == null)
                continue;

            boolean isOutgoing = false;
            if (msg.getSenderId() != null) {
                isOutgoing = msg.getSenderId().equals(userId);
            }

            String timestamp = formatTimestamp(msg.getSentAt());

            if (msg.getAttachmentDto() == null ||
                    msg.getAttachmentDto().getBytesArr() == null ||
                    msg.getAttachmentDto().getBytesArr().length == 0) {
                String senderName = null;

                if (isGroup && !isOutgoing) {
                    senderName = msg.getSenderName();
                    if (senderName == null) {
                        senderName = msg.getSenderPhone();
                    }
                }
                if (msg.getContent() != null) {
                    addMessageBubble(msg.getContent(), isOutgoing, timestamp, senderName);
                }
            } else {
                AttachmentDto attachment = msg.getAttachmentDto();

                try {
                    String url = FileUtil.saveFile(
                            attachment.getBytesArr(),
                            msg.getSenderId() + "\\Attachments",
                            attachment.getFileName());

                    String senderName = null;
                    if (isGroup && !isOutgoing) {
                        senderName = msg.getSenderName();
                        if (senderName == null) {
                            senderName = msg.getSenderPhone();
                        }
                    }

                    addAttachmentBubble(new File(url), url, attachment.getBytesArr(), isOutgoing, timestamp,
                            attachment.getFileName(), senderName);
                } catch (IOException e) {
                    System.err.println("IOException in loadChat: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    public void clearChatSelection() {
        stopAndDisposeAllMedia();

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
                Platform.runLater(() -> {
                    updateStatusDisplay(newStatus);
                    System.out.println("Chat header updated: " + contactPhone + " is now " + newStatus);
                });
            }
        };
        ClientConnectionImpl.getInstance().addStatusListener(statusListener);
    }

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
                        double targetRatio = 1.0;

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
                System.err.println("Failed to load chat image: " + e.getMessage());
                e.printStackTrace();
            }
        }
        // Generate color from name for avatar
        String hexColor = "#5865F2"; // Default color
        if (name != null && !name.isEmpty()) {
            try {
                hexColor = "#" + Integer.toHexString(name.hashCode()).substring(0, 6);
                if (hexColor.length() < 7) {
                    hexColor = "#5865F2";
                }
            } catch (Exception e) {
                hexColor = "#5865F2";
            }
        }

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
        Platform.runLater(() -> {
            messageScrollPane.layout();
            messageScrollPane.setVvalue(1.0);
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
