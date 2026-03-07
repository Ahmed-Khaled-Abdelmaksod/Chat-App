package gov.iti.jets.controller;

import gov.iti.jets.callbacks.ClientConnectionImpl;
import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.dto.BaseMessageDto;
import gov.iti.jets.dto.ChatDto;
import gov.iti.jets.enums.UserStatus;

import gov.iti.jets.interfaces.ConversationService;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.rmiservices.ConversationServiceGetter;
import gov.iti.jets.rmiservices.ServiceFactory;
import gov.iti.jets.controller.cell.ChatListCell;
import gov.iti.jets.util.ConfigManager;
import gov.iti.jets.util.ImageUtils;
import gov.iti.jets.util.StageCoordinator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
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
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;

/**
 * Controller for the Main Dashboard - the app shell with navigation rail.
 */
public class MainDashboardController implements Initializable {

    // Navigation Rail
    @FXML
    private VBox navRail;
    @FXML
    private StackPane userAvatarPane;
    @FXML
    private Circle userAvatar;
    @FXML
    private ImageView userAvatarImage;
    @FXML
    private Circle statusDot;

    @FXML
    private Button navChats;
    @FXML
    private Button navContacts;
    @FXML
    private Button navCreateGroup;
    @FXML
    private Button navNotifications;
    @FXML
    private Button navSettings;
    @FXML
    private Button navLogout;

    // List Pane
    @FXML
    private VBox listPane;
    @FXML
    private Label listPaneTitle;
    @FXML
    private TextField searchField;
    @FXML
    private ListView<ChatDto> chatListView;
    @FXML
    private VBox contactsPane;

    // Injected from fx:include - the ChatView controller
    @FXML
    private ChatViewController chatViewController;

    // Chat list management
    private ObservableList<ChatDto> allChatsItems = FXCollections.observableArrayList();
    private FilteredList<ChatDto> filteredChats;
    private SortedList<ChatDto> sortedChats;

    // Status context menu
    private ContextMenu statusMenu;

    // Current active nav item
    private Button activeNavItem;

    // Status listener reference
    private BiConsumer<String, UserStatus> statusListener;

    // Incoming message listener reference
    private java.util.function.Consumer<BaseMessageDto> incomingMessageListener;

    // Track current open chat to avoid redundant loads and maintain selection
    // stability
    private Long currentChatId;

    // New group listener reference
    private java.util.function.Consumer<ChatDto> newGroupListener;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        activeNavItem = navChats;
        updateProfilePicture();

        // Initialize user status and bind listener
        String currentStatus = UserSession.getInstance().getStatus();
        if (currentStatus != null) {
            mapAndSetStatus(currentStatus);
        } else {
            setStatus("online"); // Default
        }

        // Listen for future status changes
        UserSession.getInstance().statusProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                // Must run on FX thread if updated from background thread
                javafx.application.Platform.runLater(() -> mapAndSetStatus(newVal));
            }
        });
        initializeStatusMenu();
        initializeChatList();
        setupSearchListener();

        // Register client for callbacks (message receiving)
        try {
            String phoneNumber = UserSession.getInstance().getPhoneNumber();
            if (phoneNumber != null) {
                ConversationService conversationService = ConversationServiceGetter
                        .getConversationService();
                conversationService.registerClient(phoneNumber,
                        gov.iti.jets.callbacks.ClientConnectionImpl.getInstance());
                System.out.println("Client registered regarding ConversationService for phone: " + phoneNumber);
            }
        } catch (Exception e) {
            System.err.println("Failed to register client for messaging: " + e.getMessage());
            e.printStackTrace();
        }

        // Register for real-time status updates in the chat list
        registerStatusListener();

        // Register for incoming messages to update chat list
        registerIncomingMessageListener();

        // Register for new group chat notifications
        registerNewGroupListener();

        // check if ther are pending chats, from the contacts screen
        ChatDto pendingChat = UserSession.getInstance().consumePendingChat();
        if (pendingChat != null) {
            System.out.println("MainDashboard: Opening pending chat: " + pendingChat.getName());
            openChat(pendingChat);
            // Optionally select it in the list if it exists
            chatListView.getItems().stream()
                    .filter(c -> c.getChatId().equals(pendingChat.getChatId()))
                    .findFirst()
                    .ifPresent(c -> chatListView.getSelectionModel().select(c));
        }
    }

    /**
     * Registers a listener for contact status updates to refresh the chat list in
     * real-time.
     */
    private void registerStatusListener() {
        statusListener = (contactPhone, newStatus) -> {
            // Find matching chat by receiver phone and update status (private chats only)
            for (ChatDto chat : allChatsItems) {
                if (!chat.isGroup() && contactPhone.equals(chat.getReceiverPhone())) {
                    chat.setUserStatus(newStatus);

                    // Maintain selection if this chat is selected
                    ChatDto selectedChat = chatListView.getSelectionModel().getSelectedItem();
                    allChatsItems.set(allChatsItems.indexOf(chat), chat);
                    if (selectedChat != null && selectedChat.getChatId().equals(chat.getChatId())) {
                        chatListView.getSelectionModel().select(chat);
                    }

                    System.out.println("Chat list updated: " + chat.getName() + " is now " + newStatus);
                    break;
                }
            }
        };
        ClientConnectionImpl.getInstance().addStatusListener(statusListener);
    }

    /**
     * Registers a listener for incoming messages to update the chat list in
     * real-time.
     * Updates the last message and sorts the chat list when a message is received.
     */
    private void registerIncomingMessageListener() {
        incomingMessageListener = (message) -> {
            // Extract message content
            String lastMessage;
            if (message.getAttachmentDto() != null &&
                    message.getAttachmentDto().getBytesArr() != null &&
                    message.getAttachmentDto().getBytesArr().length > 0) {
                lastMessage = "📎 Attachment";
            } else {
                lastMessage = message.getContent();
            }

            // Update chat list (already on JavaFX thread via ClientConnectionImpl)
            Long chatId = message.getChatId();
            if (chatId != null) {
                // Try to update existing chat
                boolean chatExists = updateChatListItem(chatId, lastMessage);

                // If chat doesn't exist, fetch it and add to list
                if (!chatExists) {
                    addNewChatToList(chatId, lastMessage);
                }
            }
        };
        ClientConnectionImpl.getInstance().addMessageListener(incomingMessageListener);
    }

    /**
     * Registers a listener for new group chat notifications.
     * Adds the new group to the chat list when received via RMI callback.
     */
    private void registerNewGroupListener() {
        newGroupListener = (chatDto) -> {
            // Check if this chat already exists in the list
            boolean exists = allChatsItems.stream()
                    .anyMatch(c -> c.getChatId().equals(chatDto.getChatId()) && c.isGroup());

            if (!exists) {
                allChatsItems.add(chatDto);
                chatListView.refresh();
                System.out.println("New group added to chat list: " + chatDto.getName());
            }
        };
        ClientConnectionImpl.getInstance().addNewGroupListener(newGroupListener);
    }

    /**
     * Fetches a single chat from the server and adds it to the list.
     * Called when a message arrives for a chat that's not in the local list.
     */
    private void addNewChatToList(Long chatId, String lastMessage) {
        try {
            Long userId = UserSession.getInstance().getUserId();
            if (userId == null)
                return;

            // Fetch all chats from server (this will include the new chat)
            List<ChatDto> allChats = ServiceFactory.getInstance()
                    .getChatService()
                    .getAllChats(userId);

            // Find the new chat
            ChatDto newChat = allChats.stream()
                    .filter(c -> c.getChatId().equals(chatId))
                    .findFirst()
                    .orElse(null);

            if (newChat != null) {
                // Update with the latest message
                newChat.setLastMessage(lastMessage);
                newChat.setTimestamp(new java.sql.Timestamp(System.currentTimeMillis()));

                // Add to the underlying list (SortedList will handle sorting)
                allChatsItems.add(newChat);

                chatListView.refresh();
                System.out.println("New chat added to list: " + newChat.getName());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error adding new chat to list: " + e.getMessage());
        }
    }

    /**
     * Updates the user's profile picture in the navigation rail avatar.
     * Handles proper centering and cropping to fit the circular avatar.
     */
    public void updateProfilePicture() {
        UserSession userSession = UserSession.getInstance();
        try {
            String url = userSession.getProfilePictureUrl();
            if (url != null && !url.isBlank()) {
                byte[] imageBytes = FileUtil.loadProfilePicture(url);
                Image image = ImageUtils.bytesToImage(imageBytes);

                if (image != null) {
                    // Set the image to the ImageView
                    userAvatarImage.setImage(image);

                    // Disable preserve ratio to fill the circular area
                    userAvatarImage.setPreserveRatio(false);

                    // Get the circle diameter from the userAvatar circle
                    double diameter = userAvatar.getRadius() * 2.0;
                    userAvatarImage.setFitWidth(diameter);
                    userAvatarImage.setFitHeight(diameter);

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
                            userAvatarImage.setViewport(
                                    new javafx.geometry.Rectangle2D(xOffset, 0, viewportWidth, imageHeight));
                        } else if (aspectRatio < targetRatio) {
                            // Image is taller - crop top/bottom to center the content
                            double viewportHeight = imageWidth;
                            double yOffset = (imageHeight - viewportHeight) / 2.0;
                            userAvatarImage.setViewport(
                                    new javafx.geometry.Rectangle2D(0, yOffset, imageWidth, viewportHeight));
                        }
                        // If aspectRatio == targetRatio, no viewport adjustment needed
                    }
                }
            }
        } catch (Exception e) {
            // Silently fail and keep default avatar
            e.printStackTrace();
        }
    }

    private void initializeStatusMenu() {
        statusMenu = new ContextMenu();

        MenuItem available = new MenuItem("🟢 Available");
        available.setOnAction(e -> setStatus("online"));

        MenuItem busy = new MenuItem("🔴 Busy");
        busy.setOnAction(e -> setStatus("busy"));

        MenuItem away = new MenuItem("🟡 Away");
        away.setOnAction(e -> setStatus("away"));

        MenuItem offline = new MenuItem("⚫ Appear Offline");
        offline.setOnAction(e -> setStatus("offline"));

        statusMenu.getItems().addAll(available, busy, away, new SeparatorMenuItem(), offline);
    }

    private void initializeChatList() {
        // Apply custom cell factory
        chatListView.setCellFactory(listView -> new ChatListCell());

        // Initialize lists for search and sort
        filteredChats = new FilteredList<>(allChatsItems, p -> true);
        sortedChats = new SortedList<>(filteredChats);

        // Set the comparator for sorting (most recent first)
        sortedChats.setComparator((c1, c2) -> {
            if (c1.getTimestamp() == null && c2.getTimestamp() == null)
                return 0;
            if (c1.getTimestamp() == null)
                return 1;
            if (c2.getTimestamp() == null)
                return -1;
            return c2.getTimestamp().compareTo(c1.getTimestamp());
        });

        // Bind the list to the view
        chatListView.setItems(sortedChats);

        // Fetch chats from server
        try {
            Long userId = UserSession.getInstance().getUserId();
            if (userId != null) {
                List<ChatDto> chats = ServiceFactory.getInstance().getChatService().getAllChats(userId);
                allChatsItems.setAll(chats);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error fetching chats: " + e.getMessage());
        }

        // Handle chat selection
        chatListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                openChat(newVal);
            }
        });
    }

    private void openChat(ChatDto chat) {
        if (chat == null)
            return;

        // Avoid redundant loading if already open
        if (chat.getChatId().equals(currentChatId)) {
            System.out.println("Chat already open: " + chat.getName());
            return;
        }

        try {
            currentChatId = chat.getChatId();
            Long userId = UserSession.getInstance().getUserId();
            if (userId == null) {
                System.err.println("User not logged in");
                return;
            }

            List<? extends BaseMessageDto> messages;

            if (chat.isGroup()) {
                messages = ServiceFactory.getInstance()
                        .getChatService()
                        .getGroupMessages(chat.getChatId());
            } else {
                messages = ServiceFactory.getInstance()
                        .getChatService()
                        .getMessagesByChatId(chat.getChatId(), userId);
            }

            // Load chat view with data
            if (chatViewController != null) {
                chatViewController.loadChat(
                        chat.getChatId(),
                        chat.getName(),
                        chat.getProfileImageUrl(),
                        chat.getUserStatus(),
                        messages,
                        userId,
                        chat.getReceiverPhone(),
                        chat.isGroup(),
                        chat.getReceiverBio());

                // Register callback to update chat list when messages are sent
                chatViewController.setOnMessageSentCallback((chatId, lastMessage) -> {
                    javafx.application.Platform.runLater(() -> updateChatListItem(chatId, lastMessage));
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error loading chat messages: " + e.getMessage());
        }
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String search = newVal.toLowerCase().trim();
            filteredChats.setPredicate(chat -> {
                if (search.isEmpty()) {
                    return true;
                }
                return chat.getName().toLowerCase().contains(search);
            });
        });
    }

    /**
     * Updates a chat list item with new last message and timestamp, then sorts the
     * list.
     * Called when a message is sent to update the chat list in real-time.
     * 
     * @return true if the chat was found and updated, false otherwise.
     */
    private boolean updateChatListItem(Long chatId, String lastMessage) {
        // Find the currently selected chat to maintain selection after move
        ChatDto selectedChat = chatListView.getSelectionModel().getSelectedItem();

        // Find the chat in the underlying list
        for (int i = 0; i < allChatsItems.size(); i++) {
            ChatDto chat = allChatsItems.get(i);
            if (chat.getChatId().equals(chatId)) {
                // Update last message and timestamp
                chat.setLastMessage(lastMessage);
                chat.setTimestamp(new java.sql.Timestamp(System.currentTimeMillis()));

                // Trigger re-sort and refresh by replacing the item
                allChatsItems.set(i, chat);
                chatListView.refresh();

                // If the updated chat was selected, re-select it to follow its new position
                if (selectedChat != null && selectedChat.getChatId().equals(chatId)) {
                    chatListView.getSelectionModel().select(chat);
                }

                System.out.println("Chat list updated and sorted: " + chat.getName() + " - " + lastMessage);
                return true;
            }
        }
        return false;
    }

    // ===== Status Methods =====

    @FXML
    private void showStatusMenu() {
        statusMenu.show(userAvatarPane,
                userAvatarPane.localToScreen(userAvatarPane.getBoundsInLocal()).getMinX() + 60,
                userAvatarPane.localToScreen(userAvatarPane.getBoundsInLocal()).getMinY());
    }

    @FXML
    private void showMyProfile() {
        openDialog("/views/dialogs/MyProfileDialog.fxml", "My Profile");
        updateProfilePicture();
    }

    private void setStatus(String status) {
        statusDot.getStyleClass().removeAll("status-online", "status-busy", "status-away", "status-offline");
        statusDot.getStyleClass().add("status-" + status);
        System.out.println("Status changed to: " + status);
        // TODO: Notify server of status change
    }

    private void mapAndSetStatus(String rawStatus) {
        if (rawStatus == null)
            return;

        switch (rawStatus) {
            case "ONLINE_AVAILABLE":
                setStatus("online");
                break;
            case "ONLINE_BUSY":
                setStatus("busy");
                break;
            case "ONLINE_AWAY":
                setStatus("away");
                break;
            case "OFFLINE":
                setStatus("offline");
                break;
            default:
                setStatus("online");
                break;
        }
    }

    // ===== Navigation Methods =====

    private void setActiveNav(Button navItem) {
        if (activeNavItem != null) {
            activeNavItem.getStyleClass().remove("active");
        }
        navItem.getStyleClass().add("active");
        activeNavItem = navItem;
    }

    @FXML
    private void showChats() {
        setActiveNav(navChats);
        listPaneTitle.setText("Chats");
        chatListView.setVisible(true);
        chatListView.setManaged(true);
        contactsPane.setVisible(false);
        contactsPane.setManaged(false);
    }

    @FXML
    private void showContacts() {
        setActiveNav(navContacts);
        listPaneTitle.setText("Contacts");
        chatListView.setVisible(false);
        chatListView.setManaged(false);
        contactsPane.setVisible(true);
        contactsPane.setManaged(true);
    }

    @FXML
    private void showCreateGroupDialog() {
        openDialog("/views/dialogs/CreateGroupDialog.fxml", "Create Group");
    }

    @FXML
    private void showNotifications() {
        openDialog("/views/dialogs/NotificationsDialog.fxml", "Notifications");
    }

    @FXML
    private void showSettings() {
        // Settings dialog delayed - show coming soon message
        System.out.println("Settings clicked - coming soon");
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Settings");
        alert.setHeaderText(null);
        alert.setContentText("Settings feature coming soon!");
        alert.showAndWait();
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("You will need to sign in again next time.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    String phoneNumber = UserSession.getInstance().getPhoneNumber();

                    // Unregister client from conversation service
                    if (phoneNumber != null) {
                        try {
                            ConversationService conversationService = ConversationServiceGetter
                                    .getConversationService();
                            conversationService.unregisterClient(phoneNumber);
                            System.out.println("Client unregistered from ConversationService");
                        } catch (Exception e) {
                            System.err.println("Error unregistering client: " + e.getMessage());
                            e.printStackTrace();
                        }
                    }

                    // Update user status to offline on server
                    try {
                        Long userId = UserSession.getInstance().getUserId();
                        if (userId != null) {
                            // Assuming there's a method to update user status
                            // ServiceFactory.getInstance().getUserService().updateStatus(userId,
                            // "offline");
                        }
                    } catch (Exception e) {
                        System.err.println("Error updating user status: " + e.getMessage());
                    }

                    ConfigManager.updateState(phoneNumber, "", false, false);
                    // Clear user session
                    UserSession.getInstance().clear();

                    // Switch to login view
                    StageCoordinator.getInstance().switchToView(StageCoordinator.LOGIN_VIEW);

                } catch (Exception e) {
                    System.err.println("Error during logout: " + e.getMessage());
                    e.printStackTrace();

                    // Even if there's an error, still try to switch to login
                    StageCoordinator.getInstance().switchToView(StageCoordinator.LOGIN_VIEW);
                }
            }
        });
    }

    // ===== Dialog Helper =====

    private void openDialog(String fxmlPath, String title) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                System.err.println("Dialog FXML not found: " + fxmlPath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(title);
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
            System.err.println("Error loading dialog: " + fxmlPath);
            e.printStackTrace();
        }
    }
}
