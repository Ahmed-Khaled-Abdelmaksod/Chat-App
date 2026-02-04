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
import javafx.scene.control.ButtonBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.DoubleProperty;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for the Chat Conversation View.
 * Handles message display and sending with enhanced media support.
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

    // Media player tracking
    private MediaPlayer currentAudioPlayer;
    private Map<Button, MediaPlayer> audioPlayers = new HashMap<>();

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
                if (image != null) logoImage.setImage(image);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles incoming messages from network thread - MUST use Platform.runLater for UI updates
     */
    private void onIncomingMessage(BaseMessageDto msg) {
        System.out.println("ChatView received msg: " + msg);
        System.out.println("Message from " + msg.getSenderName());

        // Check if message belongs to current chat
        if (currentChatId != null && currentChatId.equals(msg.getChatId())) {
            // Check if it's from the other person (not from us)
            if (!msg.getSenderId().equals(currentUserId)) {

                // CRITICAL: Network callbacks run on network thread, not FX thread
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
                                        attachment.getFileName()
                                );

                                addAttachmentBubble(
                                        new File(url),
                                        url,
                                        attachment.getBytesArr(),
                                        false,
                                        timestamp,
                                        attachment.getFileName(),
                                        senderName
                                );
                            } catch (IOException e) {
                                e.printStackTrace();
                                System.err.println("IOException in onIncomingMessage: " + e.getMessage());

                                // Show error in UI
                                addMessageBubble(
                                        "[Error: Could not load attachment]",
                                        false,
                                        timestamp,
                                        senderName
                                );
                            }
                        } else {
                            // Text message only
                            addMessageBubble(msg.getContent(), false, timestamp, senderName);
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
            int lines = newVal.split("\n").length;
            messageInput.setPrefRowCount(Math.min(lines, 5));
        });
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
        // Prevent sending if no chat / receiver selected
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
                    groupMsgDto.setSenderPhone(gov.iti.jets.model.UserSession.getInstance().getPhoneNumber());
                    groupMsgDto.setContent(text);
                    groupMsgDto.setSentAt(java.time.LocalDateTime.now());
                    groupMsgDto.setSenderName(UserSession.getInstance().getDisplayName());
                    groupMsgDto.setGroupName(contactName.getText());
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
                    msgDto.setSenderName(UserSession.getInstance().getDisplayName());
                    ConversationServiceGetter.getConversationService().sendPrivateMessage(msgDto);
                    System.out.println("Message sent to " + receiverPhone);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleAttachment() {
        // Prevent attachment if no chat / receiver selected
        if (!canSendInCurrentChat()) {
            AlertUtils.showError("No chat selected", "Please select a chat or receiver before attaching files.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select File to Send");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("Videos", "*.mp4", "*.avi", "*.mov", "*.mkv"),
                new FileChooser.ExtensionFilter("Audio", "*.mp3", "*.wav", "*.m4a", "*.ogg"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx", "*.txt")
        );

        Stage stage = (Stage) btnAttach.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile == null) return;

        try {
            // Read bytes
            byte[] fileBytes = gov.iti.jets.commonutil.FileUtil.fileToBytes(selectedFile);
            if (fileBytes == null) {
                AlertUtils.showError("File error", "Failed to read file.");
                return;
            }

            // Save locally to attachments folder
            String savedPath = gov.iti.jets.commonutil.FileUtil.saveFile(
                    fileBytes, "attachments", selectedFile.getName()
            );

            // Build attachment DTO
            AttachmentDto attachmentDto = new AttachmentDto(
                    currentUserId,
                    selectedFile.getName(),
                    "file/" + selectedFile.getName().substring(
                            Math.max(0, selectedFile.getName().lastIndexOf('.') + 1)
                    ),
                    fileBytes
            );

            // Create message DTO and send to server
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
                    System.out.println("Message with attachment sent to group");
                } catch (Exception e) {
                    e.printStackTrace();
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
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // Add preview bubble to chat (outgoing)
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));
            addAttachmentBubble(selectedFile, savedPath, fileBytes, true, timestamp, selectedFile.getName(), null);

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("File Error", "Error while attaching file.");
        }
    }

    private void addAttachmentBubble(File selectedFile, String savedPath, byte[] fileBytes, boolean isOutgoing,
                                     String timestamp, String fileName) {
        addAttachmentBubble(selectedFile, savedPath, fileBytes, isOutgoing, timestamp, fileName, null);
    }

    private void addAttachmentBubble(File selectedFile, String savedPath, byte[] fileBytes, boolean isOutgoing,
                                     String timestamp, String fileName, String senderName) {
        HBox bubbleContainer = new HBox();
        bubbleContainer.setAlignment(isOutgoing ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        VBox bubble = new VBox(6);
        bubble.getStyleClass().add(isOutgoing ? "chat-bubble-outgoing" : "chat-bubble-incoming");
        bubble.setMaxWidth(400);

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
        Label timeLabel = new Label(timestamp);
        timeLabel.getStyleClass().add("message-timestamp");
        if (isOutgoing) timeLabel.getStyleClass().add("message-timestamp-outgoing");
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
                filenameLower.endsWith(".webm") || filenameLower.endsWith(".flv")) {
            return AttachmentType.VIDEO;
        } else if (filenameLower.endsWith(".mp3") || filenameLower.endsWith(".wav") ||
                filenameLower.endsWith(".m4a") || filenameLower.endsWith(".ogg") ||
                filenameLower.endsWith(".aac") || filenameLower.endsWith(".flac")) {
            return AttachmentType.AUDIO;
        } else {
            return AttachmentType.DOCUMENT;
        }
    }

    // ===== IMAGE PREVIEW =====
    private void addImagePreview(VBox bubble, File selectedFile, String savedPath, boolean isOutgoing) {
        try {
            String imageUri = savedPath != null ? new File(savedPath).toURI().toString()
                    : selectedFile.toURI().toString();
            Image img = new Image(imageUri, 240, 0, true, true);
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitWidth(240);
            iv.setSmooth(true);
            iv.setCache(true);
            iv.setStyle("-fx-cursor: hand;");

            // Click to view full size in-chat
            iv.setOnMouseClicked(ev -> {
                openImageViewer(savedPath != null ? savedPath : selectedFile.getAbsolutePath());
            });

            bubble.getChildren().add(iv);
        } catch (Exception ex) {
            ex.printStackTrace();
            // Fallback
            Hyperlink link = new Hyperlink("📎 " + selectedFile.getName());
            link.setOnAction(ev -> openFileWithSystemApp(savedPath != null ? savedPath : selectedFile.getAbsolutePath()));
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

            // Create a thumbnail with play button overlay
            StackPane videoPreview = new StackPane();
            videoPreview.setPrefSize(240, 180);
            videoPreview.setMaxSize(240, 180);
            videoPreview.setStyle("-fx-background-color: #000000; -fx-cursor: hand;");

            // Background rectangle
            Rectangle bgRect = new Rectangle(240, 180);
            bgRect.setFill(Color.BLACK);

            // Play button circle
            Circle playCircle = new Circle(30);
            playCircle.setFill(Color.rgb(255, 255, 255, 0.9));
            playCircle.setStroke(Color.rgb(0, 0, 0, 0.3));
            playCircle.setStrokeWidth(2);

            // Play triangle
            javafx.scene.shape.Polygon playTriangle = new javafx.scene.shape.Polygon();
            playTriangle.getPoints().addAll(
                    -8.0, -12.0,
                    -8.0, 12.0,
                    12.0, 0.0
            );
            playTriangle.setFill(Color.rgb(0, 120, 215));

            StackPane playButton = new StackPane(playCircle, playTriangle);

            videoPreview.getChildren().addAll(bgRect, playButton);

            // Click to open video in new window
            videoPreview.setOnMouseClicked(ev -> {
                openVideoViewer(videoPath);
            });

            bubble.getChildren().add(videoPreview);

        } catch (Exception ex) {
            ex.printStackTrace();
            addFallbackLink(bubble, videoPath, "📹 Video");
        }
    }

    // ===== AUDIO PREVIEW
    private void addAudioPreview(VBox bubble, String audioPath, String fileName, boolean isOutgoing) {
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
            audioContainer.setPrefWidth(280);

            // Play/Pause button
            Button playButton = new Button("▶");
            playButton.setStyle("-fx-background-color: #0078d4; -fx-text-fill: white; " +
                    "-fx-background-radius: 50%; -fx-min-width: 36px; -fx-min-height: 36px; " +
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

            // Player ready listener to get duration
            player.setOnReady(() -> {
                Duration total = player.getTotalDuration();
                durationLabel.setText(formatDuration(total));
            });

            // Play/Pause logic
            playButton.setOnAction(e -> {
                if (player.getStatus() == MediaPlayer.Status.PLAYING) {
                    player.pause();
                    playButton.setText("▶");
                } else {
                    // Stop other audio players
                    stopAllAudioPlayers(playButton);
                    player.play();
                    playButton.setText("⏸");
                }
            });

            // Update duration label during playback
            player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                durationLabel.setText(formatDuration(newTime));
            });

            // Reset when finished
            player.setOnEndOfMedia(() -> {
                player.stop();
                player.seek(Duration.ZERO);
                playButton.setText("▶");
                durationLabel.setText(formatDuration(player.getTotalDuration()));
            });

            bubble.getChildren().add(audioContainer);

        } catch (Exception ex) {
            ex.printStackTrace();
            addFallbackLink(bubble, audioPath, "🎵 " + fileName);
        }
    }

    // ===== DOCUMENT PREVIEW =====
    private void addDocumentPreview(VBox bubble, String filePath, String fileName, byte[] fileBytes) {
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
            openFileWithSystemApp(filePath);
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
        if (lower.endsWith(".pdf")) return "📄";
        if (lower.endsWith(".doc") || lower.endsWith(".docx")) return "📝";
        if (lower.endsWith(".txt")) return "📃";
        if (lower.endsWith(".rtf")) return "📄";

        // Spreadsheets
        if (lower.endsWith(".xls") || lower.endsWith(".xlsx")) return "📊";
        if (lower.endsWith(".csv")) return "📊";

        // Presentations
        if (lower.endsWith(".ppt") || lower.endsWith(".pptx")) return "📊";

        // Archives
        if (lower.endsWith(".zip") || lower.endsWith(".rar") ||
                lower.endsWith(".7z") || lower.endsWith(".tar") ||
                lower.endsWith(".gz")) return "🗜️";

        // Code files
        if (lower.endsWith(".java") || lower.endsWith(".py") ||
                lower.endsWith(".js") || lower.endsWith(".cpp") ||
                lower.endsWith(".c") || lower.endsWith(".html") ||
                lower.endsWith(".css") || lower.endsWith(".xml") ||
                lower.endsWith(".json")) return "💻";

        // Executable
        if (lower.endsWith(".exe") || lower.endsWith(".msi") ||
                lower.endsWith(".app") || lower.endsWith(".dmg")) return "⚙️";

        // Default
        return "📎";
    }

    /**
     * Returns a human-readable file type description
     */
    private String getFileType(String fileName) {
        String lower = fileName.toLowerCase();

        // Documents
        if (lower.endsWith(".pdf")) return "PDF Document";
        if (lower.endsWith(".doc")) return "Word Document";
        if (lower.endsWith(".docx")) return "Word Document";
        if (lower.endsWith(".txt")) return "Text File";
        if (lower.endsWith(".rtf")) return "Rich Text";

        // Spreadsheets
        if (lower.endsWith(".xls")) return "Excel Spreadsheet";
        if (lower.endsWith(".xlsx")) return "Excel Spreadsheet";
        if (lower.endsWith(".csv")) return "CSV File";

        // Presentations
        if (lower.endsWith(".ppt")) return "PowerPoint";
        if (lower.endsWith(".pptx")) return "PowerPoint";

        // Archives
        if (lower.endsWith(".zip")) return "ZIP Archive";
        if (lower.endsWith(".rar")) return "RAR Archive";
        if (lower.endsWith(".7z")) return "7-Zip Archive";
        if (lower.endsWith(".tar")) return "TAR Archive";
        if (lower.endsWith(".gz")) return "GZ Archive";

        // Code files
        if (lower.endsWith(".java")) return "Java Source";
        if (lower.endsWith(".py")) return "Python Script";
        if (lower.endsWith(".js")) return "JavaScript";
        if (lower.endsWith(".cpp") || lower.endsWith(".c")) return "C/C++ Source";
        if (lower.endsWith(".html")) return "HTML Document";
        if (lower.endsWith(".css")) return "Stylesheet";
        if (lower.endsWith(".xml")) return "XML File";
        if (lower.endsWith(".json")) return "JSON File";

        // Executable
        if (lower.endsWith(".exe")) return "Executable";
        if (lower.endsWith(".msi")) return "Installer";
        if (lower.endsWith(".app")) return "Application";
        if (lower.endsWith(".dmg")) return "Disk Image";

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
            viewerStage.initOwner(messageScrollPane.getScene().getWindow());
            viewerStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            openFileWithSystemApp(imagePath);
        }
    }

    /**
     * Opens a video in a new window with proper initialization order to prevent race conditions
     */
    private void openVideoViewer(String videoPath) {
        if (videoPath == null || videoPath.trim().isEmpty()) {
            AlertUtils.showError("Error", "Video path is invalid.");
            return;
        }

        File videoFile = new File(videoPath);
        if (!videoFile.exists()) {
            AlertUtils.showError("Video not found", "The video file could not be found.");
            return;
        }

        // Create all UI components first
        Stage viewerStage = new Stage();
        viewerStage.setTitle("Video Player");

        MediaPlayer mediaPlayer = null;
        MediaView mediaView = null;

        try {
            // Create media and player
            Media media = new Media(videoFile.toURI().toString());
            mediaPlayer = new MediaPlayer(media);
            final MediaPlayer finalPlayer = mediaPlayer; // For use in lambdas

            mediaView = new MediaView(mediaPlayer);
            mediaView.setPreserveRatio(true);

            // Create UI layout
            VBox root = new VBox();
            root.setStyle("-fx-background-color: #000000;");
            root.setAlignment(Pos.CENTER);

            // Controls container
            HBox controlsContainer = new HBox(12);
            controlsContainer.setAlignment(Pos.CENTER);
            controlsContainer.setStyle("-fx-padding: 12px; -fx-background-color: rgba(0, 0, 0, 0.8);");

            // Play/Pause button
            Button playPauseBtn = new Button("▶");
            playPauseBtn.setStyle("-fx-background-color: #0078d4; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-font-size: 16px; -fx-min-width: 40px; -fx-min-height: 40px; " +
                    "-fx-background-radius: 50%;");

            // Time label
            Label timeLabel = new Label("0:00 / 0:00");
            timeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");

            // Fullscreen button
            Button fullscreenBtn = new Button("⛶");
            fullscreenBtn.setStyle("-fx-background-color: #444444; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-font-size: 14px; -fx-min-width: 36px; -fx-min-height: 36px; " +
                    "-fx-background-radius: 4px;");

            controlsContainer.getChildren().addAll(playPauseBtn, timeLabel, fullscreenBtn);

            // Video container
            StackPane videoContainer = new StackPane(mediaView);
            videoContainer.setStyle("-fx-background-color: #000000;");
            videoContainer.setAlignment(Pos.CENTER);

            root.getChildren().addAll(videoContainer, controlsContainer);

            // Create scene with default size
            Scene scene = new Scene(root, 800, 600);
            viewerStage.setScene(scene);

            // Set stage properties BEFORE showing
            try {
                if (messageScrollPane != null && messageScrollPane.getScene() != null
                        && messageScrollPane.getScene().getWindow() != null) {
                    viewerStage.initOwner(messageScrollPane.getScene().getWindow());
                }
            } catch (Exception e) {
                System.err.println("Could not set stage owner: " + e.getMessage());
            }

            // CRITICAL: Show stage FIRST, before setting up media player callbacks
            viewerStage.show();

            // Now set up media player callbacks (after stage is shown)
            final MediaView finalMediaView = mediaView;

            mediaPlayer.setOnReady(() -> {
                Platform.runLater(() -> {
                    try {
                        Duration total = finalPlayer.getTotalDuration();
                        if (total != null) {
                            timeLabel.setText("0:00 / " + formatDuration(total));
                        }

                        // Resize window based on video dimensions
                        double videoWidth = media.getWidth();
                        double videoHeight = media.getHeight();

                        if (videoWidth > 0 && videoHeight > 0) {
                            double aspectRatio = videoWidth / videoHeight;

                            // Calculate optimal window size
                            double windowWidth = Math.min(videoWidth, 1200);
                            double windowHeight = windowWidth / aspectRatio;

                            if (windowHeight > 800) {
                                windowHeight = 800;
                                windowWidth = windowHeight * aspectRatio;
                            }

                            // Add space for controls (60px)
                            viewerStage.setWidth(windowWidth);
                            viewerStage.setHeight(windowHeight + 60);

                            // Set MediaView size
                            finalMediaView.setFitWidth(windowWidth);
                            finalMediaView.setFitHeight(windowHeight);
                        }

                        // Start playback AFTER everything is set up
                        try {
                            finalPlayer.play();
                            playPauseBtn.setText("⏸");
                        } catch (Exception playEx) {
                            System.err.println("Failed to play video: " + playEx.getMessage());
                            playEx.printStackTrace();
                            playPauseBtn.setText("▶");
                        }
                    } catch (Exception e) {
                        System.err.println("Error in onReady: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
            });

            // Handle errors during media loading
            mediaPlayer.setOnError(() -> {
                Platform.runLater(() -> {
                    String error = "Unknown error";
                    if (finalPlayer.getError() != null) {
                        error = finalPlayer.getError().getMessage();
                    }
                    System.err.println("Media error: " + error);
                    AlertUtils.showError("Video Error", "Could not play video: " + error);
                    viewerStage.close();
                });
            });

            // Update time label during playback
            mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                Platform.runLater(() -> {
                    try {
                        Duration total = finalPlayer.getTotalDuration();
                        if (newTime != null && total != null) {
                            timeLabel.setText(formatDuration(newTime) + " / " + formatDuration(total));
                        }
                    } catch (Exception e) {
                        // Ignore timing updates if there's an issue
                    }
                });
            });

            // Play/Pause button action
            playPauseBtn.setOnAction(e -> {
                try {
                    if (finalPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                        finalPlayer.pause();
                        playPauseBtn.setText("▶");
                    } else {
                        finalPlayer.play();
                        playPauseBtn.setText("⏸");
                    }
                } catch (Exception ex) {
                    System.err.println("Error toggling playback: " + ex.getMessage());
                }
            });

            // Fullscreen toggle
            fullscreenBtn.setOnAction(e -> {
                try {
                    viewerStage.setFullScreen(!viewerStage.isFullScreen());
                } catch (Exception ex) {
                    System.err.println("Error toggling fullscreen: " + ex.getMessage());
                }
            });

            // Reset when video ends
            mediaPlayer.setOnEndOfMedia(() -> {
                Platform.runLater(() -> {
                    playPauseBtn.setText("▶");
                    finalPlayer.seek(Duration.ZERO);
                });
            });

            // CRITICAL: Proper cleanup on close
            viewerStage.setOnCloseRequest(e -> {
                try {
                    if (finalPlayer != null) {
                        finalPlayer.stop();
                        finalPlayer.dispose();
                    }
                } catch (Exception ex) {
                    System.err.println("Error disposing media player: " + ex.getMessage());
                }
            });

        } catch (Exception e) {
            e.printStackTrace();

            // Clean up if initialization failed
            if (mediaPlayer != null) {
                try {
                    mediaPlayer.dispose();
                } catch (Exception disposeEx) {
                    // Ignore disposal errors
                }
            }

            if (viewerStage != null && viewerStage.isShowing()) {
                viewerStage.close();
            }

            AlertUtils.showError("Video Error", "Could not open video player: " + e.getMessage());

            // Fallback to system app
            openFileWithSystemApp(videoPath);
        }
    }
    private void stopAllAudioPlayers(Button exceptButton) {
        for (Map.Entry<Button, MediaPlayer> entry : audioPlayers.entrySet()) {
            if (entry.getKey() != exceptButton) {
                MediaPlayer player = entry.getValue();
                if (player.getStatus() == MediaPlayer.Status.PLAYING) {
                    player.pause();
                    entry.getKey().setText("▶");
                }
            }
        }
    }

    private HBox createWaveform(boolean isOutgoing) {
        HBox waveform = new HBox(2);
        waveform.setAlignment(Pos.CENTER);

        // Create 20 bars with random heights for visual effect
        int[] heights = {8, 12, 10, 14, 9, 16, 11, 13, 10, 15, 12, 14, 9, 11, 13, 10, 12, 14, 11, 9};
        String barColor = isOutgoing ? "#ffffff" : "#0078d4";

        for (int height : heights) {
            Rectangle bar = new Rectangle(2, height);
            bar.setFill(Color.web(barColor));
            bar.setArcWidth(2);
            bar.setArcHeight(2);
            waveform.getChildren().add(bar);
        }

        return waveform;
    }

    /*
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

            throw new IOException();
//            FileUtil.loadFile(filePath);
//            System.out.println("Opening file: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();

            // Provide more helpful error message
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
                            "You may need to install an application that can open this file type."
            );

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
                            FileUtil.loadFile(parentDir.getAbsolutePath());
                        }
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Error", "An unexpected error occurred while opening the file.");
        }
    }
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
            // Try using FileUtil first (if available in your project)
//            try {
//                FileUtil.loadFile(filePath);
//                System.out.println("Opening file: " + filePath);
//                return;
//            } catch (Exception e) {
//                // FileUtil failed, try alternative methods
//                System.out.println("FileUtil failed, trying Desktop API...");
//            }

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
                runtime.exec(new String[]{"cmd", "/c", "start", "\"\"", file.getAbsolutePath()});
                System.out.println("Opened file using Windows command: " + filePath);
            } else if (os.contains("mac")) {
                // macOS
                runtime.exec(new String[]{"open", file.getAbsolutePath()});
                System.out.println("Opened file using macOS command: " + filePath);
            } else if (os.contains("nix") || os.contains("nux")) {
                // Linux/Unix
                runtime.exec(new String[]{"xdg-open", file.getAbsolutePath()});
                System.out.println("Opened file using Linux command: " + filePath);
            } else {
                throw new IOException("Unsupported operating system: " + os);
            }

        } catch (IOException e) {
            e.printStackTrace();

            // Provide more helpful error message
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
                            "You may need to install an application that can open this file type."
            );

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
                        ex.printStackTrace();
                        AlertUtils.showError("Error", "Could not open file location.");
                    }
                }
            });
        } catch (Exception e) {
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
            // Try FileUtil first if available
            try {
                FileUtil.loadFile(folderPath);
                return;
            } catch (Exception e) {
                // FileUtil failed, try alternative methods
            }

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
                runtime.exec(new String[]{"explorer", folderPath});
            } else if (os.contains("mac")) {
                // macOS - opens in Finder
                runtime.exec(new String[]{"open", folderPath});
            } else if (os.contains("nix") || os.contains("nux")) {
                // Linux - opens in file manager
                runtime.exec(new String[]{"xdg-open", folderPath});
            } else {
                throw new IOException("Unsupported operating system");
            }
        } catch (IOException e) {
            throw e;
        }
    }

    private void addFallbackLink(VBox bubble, String filePath, String displayText) {
        Hyperlink link = new Hyperlink(displayText);
        link.setOnAction(ev -> openFileWithSystemApp(filePath));
        bubble.getChildren().add(link);
    }

    private String formatDuration(Duration duration) {
        if (duration == null) return "0:00";
        int minutes = (int) duration.toMinutes();
        int seconds = (int) (duration.toSeconds() % 60);
        return String.format("%d:%02d", minutes, seconds);
    }

    @FXML
    private void showEmojiPicker() {
        if (!canSendInCurrentChat()) {
            AlertUtils.showError("No chat selected", "Please select a chat to use emojis.");
            return;
        }
        messageInput.appendText("😊");
    }

    @FXML
    private void handleVoiceCall() {
        System.out.println("Starting voice call...");
        showNotImplementedAlert("Voice Call");
    }

    @FXML
    private void handleVideoCall() {
        System.out.println("Starting video call...");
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
        if (currentChatId == null && (receiverPhone == null || receiverPhone.isBlank())) {
            AlertUtils.showError("No contact", "Select a contact to view profile.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dialogs/ContactProfileView.fxml"));
            Parent root = loader.load();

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

    private void stopAndDisposeAllMedia() {
        // Stop and dispose all audio players
        for (MediaPlayer player : audioPlayers.values()) {
            if (player != null) {
                player.stop();
                player.dispose();
            }
        }
        audioPlayers.clear();

        // Stop and dispose current audio player reference
        if (currentAudioPlayer != null) {
            currentAudioPlayer.stop();
            currentAudioPlayer.dispose();
            currentAudioPlayer = null;
        }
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

        boolean canSend = canSendInCurrentChat();
        setInputEnabled(canSend);

        UserSession.getInstance().setCurrentOpenedChat(chatId);

        contactName.setText(name);
        updateStatusDisplay(status);
        loadChatImage(imagePath, name);

        receiverBio = bio;

        messageContainer.getChildren().clear();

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
                                attachment.getFileName()
                        );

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
                        e.printStackTrace();
                        System.out.println("IOException in loadChat");
                    }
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

    private void registerStatusListener() {
        statusListener = (contactPhone, newStatus) -> {
            if (!isGroupChat && contactPhone != null && contactPhone.equals(receiverPhone)) {
                updateStatusDisplay(newStatus);
                System.out.println("Chat header updated: " + contactPhone + " is now " + newStatus);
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
                    contactAvatarImage.setPreserveRatio(false);

                    double diameter = contactAvatar.getRadius() * 2.0;
                    contactAvatarImage.setFitWidth(diameter);
                    contactAvatarImage.setFitHeight(diameter);

                    double imageWidth = receiverProfileImage.getWidth();
                    double imageHeight = receiverProfileImage.getHeight();

                    if (imageWidth > 0 && imageHeight > 0) {
                        double aspectRatio = imageWidth / imageHeight;
                        double targetRatio = 1.0;

                        if (aspectRatio > targetRatio) {
                            double viewportWidth = imageHeight;
                            double xOffset = (imageWidth - viewportWidth) / 2.0;
                            contactAvatarImage.setViewport(
                                    new javafx.geometry.Rectangle2D(xOffset, 0, viewportWidth, imageHeight));
                        } else if (aspectRatio < targetRatio) {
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
        javafx.application.Platform.runLater(() -> {
            messageScrollPane.layout();
            messageScrollPane.setVvalue(1.0);
            javafx.application.Platform.runLater(() -> {
                messageScrollPane.setVvalue(1.0);
            });
        });
    }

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

    private boolean canSendInCurrentChat() {
        if (currentChatId == null) return false;
        if (isGroupChat) return true;
        return receiverPhone != null && !receiverPhone.trim().isEmpty();
    }
}