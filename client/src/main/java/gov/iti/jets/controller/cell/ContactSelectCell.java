package gov.iti.jets.controller.cell;

import gov.iti.jets.dto.ContactDto;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.util.ColorsUtil;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.ByteArrayInputStream;
import java.util.function.Consumer;

/**
 * Custom ListCell for contact selection in Create Group dialog.
 * Shows avatar with checkbox overlay, name, and online status.
 */
public class ContactSelectCell extends ListCell<ContactSelectCell.ContactItem> {

    private final HBox container;
    private final StackPane avatarPane;
    private final Circle avatar;
    private final StackPane checkOverlay;
    private final Circle statusDot;
    private final VBox contentBox;
    private final Label nameLabel;
    private final Label statusLabel;
    private final Consumer<ContactItem> onSelectionChanged;

    public ContactSelectCell(Consumer<ContactItem> onSelectionChanged) {
        this.onSelectionChanged = onSelectionChanged;

        // Avatar
        avatar = new Circle(22);
        avatar.getStyleClass().add("contact-avatar");

        // Checkbox overlay (shown when selected)
        checkOverlay = new StackPane();
        checkOverlay.getStyleClass().add("check-overlay");
        FontIcon checkIcon = new FontIcon(FontAwesomeSolid.CHECK);
        checkIcon.setIconSize(14);
        checkIcon.setIconColor(Color.WHITE);
        checkOverlay.getChildren().add(checkIcon);
        checkOverlay.setVisible(false);

        // Status dot
        statusDot = new Circle(5);
        statusDot.getStyleClass().addAll("status-dot", "status-online");
        statusDot.setTranslateX(14);
        statusDot.setTranslateY(14);

        avatarPane = new StackPane(avatar, checkOverlay, statusDot);
        avatarPane.setAlignment(Pos.CENTER);
        avatarPane.setMinWidth(52);

        // Name
        nameLabel = new Label();
        nameLabel.getStyleClass().add("contact-name");

        // Status text
        statusLabel = new Label();
        statusLabel.getStyleClass().add("contact-status");

        contentBox = new VBox(nameLabel, statusLabel);
        contentBox.setSpacing(2);
        contentBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(contentBox, Priority.ALWAYS);

        container = new HBox(avatarPane, contentBox);
        container.setSpacing(12);
        container.setAlignment(Pos.CENTER_LEFT);
        container.getStyleClass().add("contact-select-cell");
        container.setPrefHeight(60);

        // Make entire cell clickable
        container.setOnMouseClicked(e -> {
            if (getItem() != null) {
                getItem().selected = !getItem().selected;
                updateSelection();
                if (onSelectionChanged != null) {
                    onSelectionChanged.accept(getItem());
                }
            }
        });

        setGraphic(container);
        setText(null);
    }

    @Override
    protected void updateItem(ContactItem item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
            setGraphic(null);
            avatar.setFill(null);
        } else {
            nameLabel.setText(item.name);

            if (item.getDto().getPicture() != null) {

                Image image = new Image(
                        new ByteArrayInputStream(item.getDto().getPicture())
                );

                avatar.setFill(new ImagePattern(image));

            } else {
                avatar.setFill(Color.web(item.avatarColor));
            }


            // Status - use proper color mapping
            String statusText = getStatusText(item.status);
            String statusColor = getStatusColor(item.status);

            statusLabel.setText(statusText);
            statusLabel.setStyle("-fx-text-fill: " + statusColor + ";");
            statusDot.setFill(Color.web(statusColor));

            updateSelection();

            setGraphic(container);
        }
    }

    /**
     * Returns the display text for a given UserStatus.
     */
    public static String getStatusText(UserStatus status) {
        if (status == null)
            return "Offline";
        return switch (status) {
            case ONLINE_AVAILABLE -> "Available";
            case ONLINE_BUSY -> "Busy";
            case ONLINE_AWAY -> "Away";
            case OFFLINE -> "Offline";
        };
    }

    /**
     * Returns the hex color code for a given UserStatus.
     */
    public static String getStatusColor(UserStatus status) {
        if (status == null)
            return "#747F8D";
        return switch (status) {
            case ONLINE_AVAILABLE -> "#3BA55C"; // Green
            case ONLINE_BUSY -> "#ED4245"; // Red
            case ONLINE_AWAY -> "#FAA61A"; // Orange
            case OFFLINE -> "#747F8D"; // Gray
        };
    }

    private void updateSelection() {
        if (getItem() != null && getItem().selected) {
            checkOverlay.setVisible(true);
            container.getStyleClass().add("selected");
        } else {
            checkOverlay.setVisible(false);
            container.getStyleClass().remove("selected");
        }
    }

    /**
     * Data class for contact items.
     */
    public static class ContactItem {
        private final ContactDto dto;
        public final String id;
        public final String name;
        public final String phone;
        public byte[] profilePicture;
        public final String avatarColor;
        public UserStatus status;
        public boolean selected;

        public ContactItem(ContactDto dto) {
            this.dto = dto;
            this.id = String.valueOf(dto.getContactId());
            this.name = String.valueOf(dto.getDisplayName());
            this.phone = String.valueOf(dto.getPhone());
            this.avatarColor = ColorsUtil.generateColor(id);
            this.status = dto.getStatus() != null ? dto.getStatus() : UserStatus.OFFLINE;
            this.selected = false;

            this.profilePicture = dto.getPicture();
        }

        public void setProfilePicture(byte[] pic){
            profilePicture = pic;
        }
        public byte[] getProfilePicture(){
            return profilePicture;
        }

        public ContactDto getDto() {
            return dto;
        }
    }
}
