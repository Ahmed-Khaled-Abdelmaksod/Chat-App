package gov.iti.jets.util;
import java.io.*;
import java.util.*;

public class ConfigManager {
    private static final String APP_DIR = System.getProperty("user.home") + File.separator + ".jconnect";
    private static final String CONFIG_FILE = APP_DIR + File.separator + "sessions.xml";
    private static final Properties props = new Properties();

    public static void init() {
        try {
            File dir = new File(APP_DIR);
            if (!dir.exists()) dir.mkdirs();

            File file = new File(CONFIG_FILE);
            if (file.exists()) {
                try (FileInputStream fis = new FileInputStream(file)) {
                    props.loadFromXML(fis);
                }
            } else {
                saveToFile();
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
            //e.printStackTrace();
        }
    }

    public static String findAvailableSession() {
        String allUsers = props.getProperty("all_users", "");
        if (allUsers.isEmpty()) return null;

        String[] phones = allUsers.split(",");
        for (String phone : phones) {
            boolean isBusy = Boolean.parseBoolean(props.getProperty(phone + ".isAcquired", "false"));
            boolean isRemembered = Boolean.parseBoolean(props.getProperty(phone + ".isLoggedIn", "false"));

            if (!isBusy && isRemembered) return phone;
        }
        return null;
    }

    public static synchronized void updateState(String phone, String password, boolean loggedIn, boolean acquired) {
        if (phone == null || phone.isEmpty()) return;

        // Update properties
        if (password != null) props.setProperty(phone + ".password", encode(password));
        props.setProperty(phone + ".isLoggedIn", String.valueOf(loggedIn));
        props.setProperty(phone + ".isAcquired", String.valueOf(acquired));
        props.setProperty("last_phone", phone);

        // Update the global list of users
        String allUsers = props.getProperty("all_users", "");
        if (!allUsers.contains(phone)) {
            props.setProperty("all_users", allUsers.isEmpty() ? phone : allUsers + "," + phone);
        }

        saveToFile();
    }

    public static String getSavedPassword(String phone) {
        return decode(props.getProperty(phone + ".password", ""));
    }

    private static void saveToFile() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.storeToXML(fos, "JConnect Session Data");
        } catch (IOException e) {
            System.err.println(e.getMessage());
//            e.printStackTrace();
        }
    }

    private static String encode(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes());
    }
    private static String decode(String s) {
        return s.isEmpty() ? "" : new String(Base64.getDecoder().decode(s));
    }
}