package gov.iti.jets.controller.dialog;

import javafx.embed.swing.SwingFXUtils;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

public class CropImageDialogController {

    @FXML private StackPane imagePane;
    @FXML private ImageView imageView;
    @FXML private ImageView previewImage;

    private Rectangle selection;
    private double startX, startY;

    private byte[] croppedBytes;

    public void setImage(Image image) {
        imageView.setImage(image);
        setupSelection();
    }

    public byte[] getCroppedBytes() {
        return croppedBytes;
    }

    private void setupSelection() {

        selection = new Rectangle();
        selection.setStroke(Color.web("#00A2FF"));
        selection.setStrokeWidth(2);
        selection.setFill(Color.color(0, 0, 0, 0.3));
        selection.setVisible(false);

        imagePane.getChildren().add(selection);

        imagePane.setOnMousePressed(e -> {
            startX = e.getX();
            startY = e.getY();

            selection.setX(startX);
            selection.setY(startY);
            selection.setWidth(0);
            selection.setHeight(0);
            selection.setVisible(true);
        });

        imagePane.setOnMouseDragged(e -> {
            double x = Math.min(startX, e.getX());
            double y = Math.min(startY, e.getY());
            double w = Math.abs(e.getX() - startX);
            double h = Math.abs(e.getY() - startY);

            selection.setX(x);
            selection.setY(y);
            selection.setWidth(w);
            selection.setHeight(h);

            updatePreview();
        });
    }

    private void updatePreview() {
        WritableImage wi = cropImage();
        if (wi != null) {
            previewImage.setImage(wi);
        }
    }

    private WritableImage cropImage() {

        if (!selection.isVisible() ||
                selection.getWidth() < 2 ||
                selection.getHeight() < 2)
            return null;

        Image img = imageView.getImage();
        if (img == null) return null;

        PixelReader reader = img.getPixelReader();
        if (reader == null) return null;

        double imageViewWidth = imageView.getBoundsInLocal().getWidth();
        double imageViewHeight = imageView.getBoundsInLocal().getHeight();

        double scaleX = img.getWidth() / imageViewWidth;
        double scaleY = img.getHeight() / imageViewHeight;

        int x = (int) (selection.getX() * scaleX);
        int y = (int) (selection.getY() * scaleY);
        int w = (int) (selection.getWidth() * scaleX);
        int h = (int) (selection.getHeight() * scaleY);

        if (w <= 0 || h <= 0) return null;

        // ✅ THIS is the correct JavaFX way
        return new WritableImage(reader, x, y, w, h);
    }


    @FXML
    private void handleCrop() {
        try {
            WritableImage wi = cropImage();
            if (wi == null) return;

            BufferedImage buffered = SwingFXUtils.fromFXImage(wi, null);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(buffered, "png", baos);
            croppedBytes = baos.toByteArray();

        } catch (Exception e) {
            e.printStackTrace();
        }
        close();
    }

    @FXML
    private void handleCancel() {
        croppedBytes = null;
        close();
    }

    private void close() {
        Stage stage = (Stage) imagePane.getScene().getWindow();
        stage.close();
    }
}
