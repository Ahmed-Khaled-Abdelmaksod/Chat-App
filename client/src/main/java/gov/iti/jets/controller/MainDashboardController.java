package gov.iti.jets.controller;

import gov.iti.jets.controller.cell.ChatListCell;
import gov.iti.jets.controller.cell.ChatListCell.ChatItem;
import gov.iti.jets.util.StageCoordinator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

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
    private ListView<ChatItem> chatListView;
    @FXML
    private VBox contactsPane;

    // Status context menu
    private ContextMenu statusMenu;

    // Current active nav item
    private Button activeNavItem;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        activeNavItem = navChats;
        initializeStatusMenu();
        initializeChatList();
        setupSearchListener();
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

        // Add mock chat data with rich information
        chatListView.getItems().addAll(
                new ChatItem("1", "Ahmed Mohamed", "Hey, how are you doing? 👋", "2:45 PM",
                        "#5865F2", false, true, "online", 2),
                new ChatItem("2", "Family Group", "Mom: See you tomorrow!", "1:30 PM",
                        "#3BA55C", true, false, "offline", 0),
                new ChatItem("3", "Sara Ahmed", "Thanks for the help 👍", "12:15 PM",
                        "#ED4245", false, true, "busy", 0),
                new ChatItem("4", "Work Team", "Meeting scheduled at 3 PM", "11:00 AM",
                        "#FAA61A", true, false, "offline", 5),
                new ChatItem("5", "Omar Khaled", "Let's play tonight!", "Yesterday",
                        "#9B59B6", false, false, "away", 1),
                new ChatItem("6", "ITI Study Group", "Can someone share notes?", "Yesterday",
                        "#1ABC9C", true, false, "offline", 12),
                new ChatItem("7", "Khaled Hassan", "I'll call you later", "Monday",
                        "#E74C3C", false, false, "offline", 0));

        // Handle chat selection
        chatListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                System.out.println("Chat selected: " + newVal.name);
                // TODO: Load chat conversation
            }
        });
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String search = newVal.toLowerCase().trim();
            if (search.isEmpty()) {
                // Show all items - would need to implement filtering properly
                System.out.println("Showing all chats");
            } else {
                System.out.println("Searching: " + search);
            }
        });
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
    }

    private void setStatus(String status) {
        statusDot.getStyleClass().removeAll("status-online", "status-busy", "status-away", "status-offline");
        statusDot.getStyleClass().add("status-" + status);
        System.out.println("Status changed to: " + status);
        // TODO: Notify server of status change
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
                // TODO: Clear session, disconnect from server
                StageCoordinator.getInstance().switchToView(StageCoordinator.LOGIN_VIEW);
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
