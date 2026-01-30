package gov.iti.jets.util;

public class ColorsUtil {

    private static final String[] COLORS = {
            "#5865F2", // Indigo
            "#57F287", // Green
            "#ED4245", // Red
            "#FEE75C", // Yellow
            "#EB459E", // Pink
            "#3498DB", // Blue
            "#9B59B6", // Purple
            "#E67E22", // Orange
            "#1ABC9C"  // Teal
    };

    private ColorsUtil() {
    }

    public static String generateColor(String seed) {
        int hash = Math.abs(seed.hashCode());
        return COLORS[hash % COLORS.length];
    }
}
