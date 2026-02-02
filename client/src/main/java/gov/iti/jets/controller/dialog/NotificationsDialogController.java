package gov.iti.jets.controller.dialog;

import gov.iti.jets.dto.AnnouncementDto;
import gov.iti.jets.interfaces.ChatServiceInt;
import gov.iti.jets.rmiservices.ServiceFactory;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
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
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Notifications Dialog.
 * Shows friend requests and announcements as a popup.
 */
public class NotificationsDialogController implements Initializable {

    @FXML
    private VBox contentContainer;
    @FXML
    private VBox friendRequestsSection;
    @FXML
    private VBox friendRequestsList;
    @FXML
    private Label friendRequestsCount;
    @FXML
    private VBox announcementsSection;
    @FXML
    private VBox announcementsList;
    @FXML
    private Label announcementsCount;
    @FXML
    private VBox emptyState;
    @FXML
    private Button btnClose;

    private List<FriendRequest> friendRequests = new ArrayList<>();
    private List<Announcement> announcements = new ArrayList<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadMockData();
        loadAnnouncementsData();
        renderNotifications();
    }
    private void loadAnnouncementsData() {

        Task<List<AnnouncementDto>> announcementTask = new Task<List<AnnouncementDto>>() {
            @Override
            protected List<AnnouncementDto> call() throws Exception {
                ChatServiceInt chatService = ServiceFactory.getInstance().getChatService();
                return chatService.getAllAnnouncement();
            }
        };
        announcementTask.setOnSucceeded(e->{
            announcementTask.getValue().forEach(announcementDto -> {
                announcements.add((new Announcement(announcementDto.getTitle(),announcementDto.getContent(),
                        announcementDto.getSentAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))));
            });
            renderAnnouncments();
        });
        announcementTask.setOnFailed(e-> {
            System.err.println(announcementTask.getException().getMessage());
        });
        new Thread(announcementTask).start();
    }
    private void loadMockData() {
        // Mock friend requests
        friendRequests.add(new FriendRequest("Ahmed Mohamed", "01012345678", "#5865F2", "2 hours ago"));
        friendRequests.add(new FriendRequest("Sara Hassan", "01098765432", "#E74C3C", "Yesterday"));
        friendRequests.add(new FriendRequest("Omar Khaled", "01155556666", "#9B59B6", "2 days ago"));

    }

    private void renderNotifications() {
        friendRequestsList.getChildren().clear();

        // Render friend requests
        for (FriendRequest request : friendRequests) {
            friendRequestsList.getChildren().add(createFriendRequestCard(request));
        }
        friendRequestsCount.setText("(" + friendRequests.size() + ")");


        // Show/hide sections
        friendRequestsSection.setVisible(!friendRequests.isEmpty());
        friendRequestsSection.setManaged(!friendRequests.isEmpty());

        // Show empty state if nothing
        boolean hasNotifications = !friendRequests.isEmpty() || !announcements.isEmpty();
        emptyState.setVisible(!hasNotifications);
        emptyState.setManaged(!hasNotifications);
    }
    private void renderAnnouncments() {
        announcementsList.getChildren().clear();
        for (Announcement announcement : announcements) {
            announcementsList.getChildren().add(createAnnouncementCard(announcement));
        }
        announcementsCount.setText("(" + announcements.size() + ")");
        announcementsSection.setVisible(!announcements.isEmpty());
        announcementsSection.setManaged(!announcements.isEmpty());
    }
    private HBox createFriendRequestCard(FriendRequest request) {
        // Avatar
        Circle avatar = new Circle(24);
        avatar.setFill(Color.web(request.avatarColor));
        StackPane avatarPane = new StackPane(avatar);
        avatarPane.setMinWidth(54);

        // Info
        Label nameLabel = new Label(request.name);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2E3338;");
        nameLabel.setWrapText(true);

        Label phoneLabel = new Label(request.phone);
        phoneLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #72767D;");

        Label timeLabel = new Label(request.timeAgo);
        timeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #99AAB5;");

        VBox infoBox = new VBox(nameLabel, phoneLabel, timeLabel);
        infoBox.setSpacing(2);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        // Buttons
        Button acceptBtn = new Button("Accept");
        acceptBtn.getStyleClass().add("btn-primary-small");
        acceptBtn.setOnAction(e -> handleAccept(request));

        Button declineBtn = new Button("Decline");
        declineBtn.getStyleClass().add("btn-secondary-small");
        declineBtn.setOnAction(e -> handleDecline(request));

        VBox buttonsBox = new VBox(acceptBtn, declineBtn);
        buttonsBox.setSpacing(6);
        buttonsBox.setAlignment(Pos.CENTER);

        HBox card = new HBox(avatarPane, infoBox, buttonsBox);
        card.setSpacing(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("notification-card");

        return card;
    }

    private VBox createAnnouncementCard(Announcement announcement) {
        // Header
        FontIcon icon = new FontIcon(FontAwesomeSolid.BULLHORN);
        icon.setIconSize(14);
        icon.setIconColor(Color.web("#FAA61A"));

        Label titleLabel = new Label(announcement.title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2E3338;");
        titleLabel.setWrapText(true);
        HBox.setHgrow(titleLabel, Priority.ALWAYS);

        Label timeLabel = new Label(announcement.time);
        timeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #99AAB5;");

        HBox headerBox = new HBox(icon, titleLabel, timeLabel);
        headerBox.setSpacing(8);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        // Content
        Label contentLabel = new Label(announcement.content);
        contentLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #4F545C;");
        contentLabel.setWrapText(true);

        VBox card = new VBox(headerBox, contentLabel);
        card.setSpacing(8);
        card.getStyleClass().add("announcement-card");

        return card;
    }

    private void handleAccept(FriendRequest request) {
        System.out.println("Accepted friend request from: " + request.name);
        friendRequests.remove(request);
        renderNotifications();
    }

    private void handleDecline(FriendRequest request) {
        System.out.println("Declined friend request from: " + request.name);
        friendRequests.remove(request);
        renderNotifications();
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) btnClose.getScene().getWindow();
        stage.close();
    }

    // Data classes
    private record FriendRequest(String name, String phone, String avatarColor, String timeAgo) {
    }

    private record Announcement(String title, String content, String time) {
    }
}
