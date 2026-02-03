package gov.iti.jets.util;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class TimeUtil {
    public static String getTimeAgo(LocalDateTime dateTime) {
        if (dateTime == null) return "Unknown";

        long seconds = ChronoUnit.SECONDS.between(dateTime, LocalDateTime.now());

        if (seconds < 60) return "Just now";
        if (seconds < 3600) return (seconds / 60) + "m ago";
        if (seconds < 86400) return (seconds / 3600) + "h ago";
        return (seconds / 86400) + "d ago";
    }
}
