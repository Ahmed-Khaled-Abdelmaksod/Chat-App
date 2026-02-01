package gov.iti.jets.commonutil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Utility class for file operations.
 */
public final class FileUtil {

    private FileUtil() {}

    private static final String PROFILE_DIR = "profile-pictures";

    /**
     * Saves profile picture bytes to disk and returns absolute file path.
     */
    public static String saveProfilePicture(byte[] profilePicture) throws IOException {

        if (profilePicture == null || profilePicture.length == 0) {
            return null;
//            throw new IllegalArgumentException("Profile picture data is empty.");
        }

        Path directory = Paths.get(PROFILE_DIR);
        if (Files.notExists(directory)) {
            Files.createDirectories(directory);
        }

        String fileName = "profile_" + UUID.randomUUID() + ".png";
        Path filePath = directory.resolve(fileName);

        Files.write(filePath, profilePicture);

        return filePath.toString();
    }

    /**
     * Reads a profile picture file from disk and converts it to byte[].
     *
     * @param filePath absolute or relative file path
     * @return byte[] of image
     * @throws IOException if file not found or read error
     */
    public static byte[] loadProfilePicture(String filePath) throws IOException {

        if (filePath == null || filePath.isBlank()) {
//            throw new IllegalArgumentException("File path is empty.");
            return null;
        }

        Path path = Paths.get(filePath);

        if (Files.notExists(path)) {
//            throw new IllegalArgumentException("File does not exist: " + filePath);
            return null;
        }

        return Files.readAllBytes(path);
    }

    public static byte[] loadFile(String filePath) throws IOException {

        if (filePath == null || filePath.isBlank()) {
//            throw new IllegalArgumentException("File path is empty.");
            return null;
        }

        Path path = Paths.get(filePath);

        if (Files.notExists(path)) {
//            throw new IllegalArgumentException("File does not exist: " + filePath);
            return null;
        }

        return Files.readAllBytes(path);
    }


    /**
     * Saves any file bytes to disk inside a given directory and returns absolute path.
     */
    public static String saveFile(byte[] data, String directoryName, String originalFileName) throws IOException {

        if (data == null || data.length == 0) {
            return null;
        }

        Path directory = Paths.get(directoryName);
        if (Files.notExists(directory)) {
            Files.createDirectories(directory);
        }

        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }

        String fileName = originalFileName + UUID.randomUUID() + extension;
        Path filePath = directory.resolve(fileName);

        Files.write(filePath, data);

        return filePath.toString();
    }

    /**
     * Converts File to byte[]
     */
    public static byte[] fileToBytes(File file) throws IOException {
        if (file == null || !file.exists()) {
            return null;
        }
        return Files.readAllBytes(file.toPath());
    }

}
