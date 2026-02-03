package gov.iti.jets.util;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.util.Duration;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.controlsfx.control.Notifications;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import java.net.URL;

public class NotificationsManager {

    private static final String SOUND_PATH = "/sounds/notification.mp3";
    private static final int NOTIFICATIONDURATION = 5;
    private static Media media;

    static {
        try {
            URL resource = NotificationsManager.class.getResource(SOUND_PATH);
            if (resource != null) {
                media = new Media(resource.toExternalForm());
            }
        } catch (Exception e) {
            System.err.println("Could not load notification sound: " + e.getMessage());
        }
    }

    static public void showNotification(String title, String message) {

        if (media != null) {
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();
            mediaPlayer.setOnEndOfMedia(mediaPlayer::dispose);
        }

        Platform.runLater(() -> {
            FontIcon icon = new FontIcon(FontAwesomeSolid.BELL);
            icon.setIconColor(javafx.scene.paint.Color.web("#FAA61A"));
            icon.setIconSize(24);

            javafx.scene.control.Label titleLabel = new javafx.scene.control.Label(title);
            titleLabel.getStyleClass().add("notification-title");

            javafx.scene.layout.HBox header = new javafx.scene.layout.HBox(15, icon, titleLabel);
            header.setAlignment(Pos.CENTER_LEFT);


            javafx.scene.control.Label messageLabel = new javafx.scene.control.Label(message);
            messageLabel.getStyleClass().add("notification-body");
            messageLabel.setWrapText(true);

            javafx.scene.layout.VBox container = new javafx.scene.layout.VBox(8, header, messageLabel);
            container.getStyleClass().add("light-notification-container");
            container.setMinWidth(350);


            Notifications.create()
                    .graphic(container)
                    .hideAfter(Duration.seconds(5))
                    .position(Pos.BOTTOM_RIGHT)
                    .owner(StageCoordinator.getInstance().getPrimaryStage())
                    .show();
        });
    }
}