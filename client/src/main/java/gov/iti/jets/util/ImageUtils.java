package gov.iti.jets.util;

import javafx.scene.image.Image;

import java.io.*;

public final class ImageUtils {

    private ImageUtils() {}

    public static byte[] fileToBytes(File file) throws IOException {
        if (file == null) return null;
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
            }
            return bos.toByteArray();
        }
    }

    public static Image bytesToImage(byte[] bytes) {
        return new Image(new ByteArrayInputStream(bytes));
    }
}
