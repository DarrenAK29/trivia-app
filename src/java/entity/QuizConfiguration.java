package entity;

public record QuizConfiguration(int questionCount, Integer categoryId, Difficulty difficulty, QuestionType questionType,
                                Encoding encoding) {

    public enum Difficulty {
        ANY("", "Any Difficulty"),
        EASY("easy", "Easy"),
        MEDIUM("medium", "Medium"),
        HARD("hard", "Hard");

        private final String apiValue;
        private final String displayName;

        Difficulty(String apiValue, String displayName) {
            this.apiValue = apiValue;
            this.displayName = displayName;
        }

        public String getApiValue() {
            return apiValue;
        }

        /** The name players see, such as "Hard" or "Any Difficulty". */
        public String getDisplayName() {
            return displayName;
        }

        /**
         * A readable name for a difficulty as it was stored. Older saves stored
         * the API value ("hard", or "" for any); newer saves store the display name.
         */
        public static String displayNameOf(String stored) {
            if (stored == null) {
                return ANY.displayName;
            }
            String trimmed = stored.trim();
            for (Difficulty difficulty : values()) {
                if (difficulty.apiValue.equalsIgnoreCase(trimmed)
                        || difficulty.displayName.equalsIgnoreCase(trimmed)
                        || difficulty.name().equalsIgnoreCase(trimmed)) {
                    return difficulty.displayName;
                }
            }
            return trimmed;
        }
    }

    public enum QuestionType {
        ANY(""),
        MULTIPLE_CHOICE("multiple"),
        TRUE_FALSE("boolean");

        private final String apiValue;

        QuestionType(String apiValue) {
            this.apiValue = apiValue;
        }

        public String getApiValue() {
            return apiValue;
        }
    }

    public enum Encoding {
        DEFAULT("default"),
        URL_SAFE("url3986"),
        BASE64("base64");

        private final String apiValue;

        Encoding(String apiValue) {
            this.apiValue = apiValue;
        }

        public String getApiValue() {
            return apiValue;
        }
    }

    public QuizConfiguration {

        if (questionCount < 1 || questionCount > 50) {
            throw new IllegalArgumentException(
                    "Question count must be between 1 and 50.");
        }

        if (categoryId != null && categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be positive.");
        }
    }
}

