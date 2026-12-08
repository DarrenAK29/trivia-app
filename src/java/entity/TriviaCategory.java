package entity;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The quiz topics offered by Open Trivia DB: each topic's category number
 * (what the API expects) and its name (what players see).
 */
public final class TriviaCategory {

    /** Name used when the player did not pick a topic. */
    public static final String ANY = "Any Category";

    private static final Map<Integer, String> NAMES = new LinkedHashMap<>();

    static {
        NAMES.put(9, "General Knowledge");
        NAMES.put(10, "Books");
        NAMES.put(11, "Film");
        NAMES.put(12, "Music");
        NAMES.put(13, "Musicals & Theatres");
        NAMES.put(14, "Television");
        NAMES.put(15, "Video Games");
        NAMES.put(16, "Board Games");
        NAMES.put(17, "Science & Nature");
        NAMES.put(18, "Computers");
        NAMES.put(19, "Mathematics");
        NAMES.put(20, "Mythology");
        NAMES.put(21, "Sports");
        NAMES.put(22, "Geography");
        NAMES.put(23, "History");
        NAMES.put(24, "Politics");
        NAMES.put(25, "Art");
        NAMES.put(26, "Celebrities");
        NAMES.put(27, "Animals");
        NAMES.put(28, "Vehicles");
        NAMES.put(29, "Comics");
        NAMES.put(30, "Gadgets");
        NAMES.put(31, "Japanese Anime & Manga");
        NAMES.put(32, "Cartoon & Animations");
    }

    private TriviaCategory() {
    }

    /** Every topic, in category-number order: number to name. */
    public static Map<Integer, String> all() {
        return Collections.unmodifiableMap(NAMES);
    }

    /** The name of a category number; {@code null} means any category. */
    public static String nameOf(Integer categoryId) {
        if (categoryId == null) {
            return ANY;
        }
        return NAMES.getOrDefault(categoryId, "Category " + categoryId);
    }

    /**
     * A readable name for a category as it was stored. Older saves stored the
     * category number ("19") or "Any"; newer saves already store the name.
     */
    public static String displayName(String stored) {
        if (stored == null || stored.isBlank() || stored.equalsIgnoreCase("Any")) {
            return ANY;
        }
        String trimmed = stored.trim();
        if (trimmed.length() <= 9 && trimmed.chars().allMatch(Character::isDigit)) {
            return nameOf(Integer.parseInt(trimmed));
        }
        return trimmed;
    }
}
