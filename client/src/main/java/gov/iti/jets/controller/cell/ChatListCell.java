package gov.iti.jets.controller.cell;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Custom ListCell for chat list items.
 * Displays avatar, name, last message, timestamp, and unread badge.
 * Supports both direct chats and group chats with visual differentiation.
 */
import gov.iti.jets.dto.ChatDto;
import gov.iti.jets.enums.UserStatus;

import java.text.SimpleDateFormat;

/**
 * Custom ListCell for chat list items.
 * Displays avatar, name, last message, timestamp, and unread badge.
 * Supports both direct chats and group chats with visual differentiation.
 */
public class ChatListCell extends ListCell<ChatDto> {

    private final HBox container;
    private final StackPane avatarPane;
    private final Circle avatar;
    private final Circle statusDot;
    private final Label groupBadge;
    private final VBox contentBox;
    private final HBox topRow;
    private final Label nameLabel;
    private final Label timeLabel;
    private final HBox bottomRow;
    private final Label messageLabel;
    private final Label unreadBadge;

    public ChatListCell() {
        // Avatar with status dot
        avatar = new Circle(24);
        avatar.getStyleClass().add("chat-avatar");

        statusDot = new Circle(6);
        statusDot.getStyleClass().addAll("status-dot", "status-online");
        statusDot.setTranslateX(16);
        statusDot.setTranslateY(16);

        // Group badge (icon overlay)
        groupBadge = new Label();
        FontIcon groupIcon = new FontIcon(FontAwesomeSolid.USERS);
        groupIcon.setIconSize(10);
        groupIcon.setIconColor(Color.WHITE);
        groupBadge.setGraphic(groupIcon);
        groupBadge.getStyleClass().add("group-badge");
        groupBadge.setTranslateX(14);
        groupBadge.setTranslateY(-14);
        groupBadge.setVisible(false);

        avatarPane = new StackPane(avatar, statusDot, groupBadge);
        avatarPane.setAlignment(Pos.CENTER);
        avatarPane.setMinWidth(56);

        // Name label
        nameLabel = new Label();
        nameLabel.getStyleClass().add("chat-item-name");

        // Time label
        timeLabel = new Label();
        timeLabel.getStyleClass().add("chat-item-time");

        topRow = new HBox(nameLabel, timeLabel);
        topRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        // Message preview
        messageLabel = new Label();
        messageLabel.getStyleClass().add("chat-item-message");
        messageLabel.setMaxWidth(200);

        // Unread badge
        unreadBadge = new Label();
        unreadBadge.getStyleClass().add("unread-badge");
        unreadBadge.setVisible(false);

        bottomRow = new HBox(messageLabel, unreadBadge);
        bottomRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(messageLabel, Priority.ALWAYS);
        bottomRow.setSpacing(8);

        contentBox = new VBox(topRow, bottomRow);
        contentBox.setSpacing(4);
        contentBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(contentBox, Priority.ALWAYS);

        container = new HBox(avatarPane, contentBox);
        container.setSpacing(12);
        container.setAlignment(Pos.CENTER_LEFT);
        container.getStyleClass().add("chat-list-cell");

        setGraphic(container);
        setText(null);
    }

    @Override
    protected void updateItem(ChatDto item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
            setGraphic(null);
        } else {
            nameLabel.setText(item.getName());
            messageLabel.setText(item.getLastMessage());

            // Format timestamp
            if (item.getTimestamp() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("h:mm a");
                timeLabel.setText(sdf.format(item.getTimestamp()));
            } else {
                timeLabel.setText("");
            }

            // Set avatar color (Deterministic generation based on name)
            String color = "#" + Integer.toHexString(item.getName().hashCode());

            if(color.length() > 7) color = color.substring(0, 7);
            // Ensure it's a valid hex color, fallback if short
            if (color.length() < 7)
                color = "#5865F2";
            avatar.setFill(Color.web(color));

            // Show/hide group badge
            groupBadge.setVisible(item.isGroup());

            // Status dot visibility (hide for groups)
            boolean isOnline = item.getUserStatus() == UserStatus.ONLINE_AVAILABLE ||
                    item.getUserStatus() == UserStatus.ONLINE_BUSY ||
                    item.getUserStatus() == UserStatus.ONLINE_AWAY;

            statusDot.setVisible(!item.isGroup() && isOnline);

            // Update status color
            statusDot.getStyleClass().removeAll("status-online", "status-busy", "status-away", "status-offline");
            if (!item.isGroup()) {
                String statusClass = "status-offline";
                if (item.getUserStatus() != null) {
                    switch (item.getUserStatus()) {
                        case ONLINE_AVAILABLE:
                            statusClass = "status-online";
                            break;
                        case ONLINE_BUSY:
                            statusClass = "status-busy";
                            break;
                        case ONLINE_AWAY:
                            statusClass = "status-away";
                            break;
                        case OFFLINE:
                        default:
                            statusClass = "status-offline";
                            break;
                    }
                }
                statusDot.getStyleClass().add(statusClass);
            }

            // Unread badge (Mocking for now as DTO doesn't have unread count yet)
            unreadBadge.setVisible(false);

            setGraphic(container);
        }
    }
}
