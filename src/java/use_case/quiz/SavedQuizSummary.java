package use_case.quiz;

public record SavedQuizSummary(
        String id,
        String category,
        String difficulty,
        int answeredCount,
        int questionCount,
        String savedAt) {

    public SavedQuizSummary(
            String id,
            String category,
            String difficulty,
            int answeredCount,
            int questionCount) {

        this(id, category, difficulty,
                answeredCount, questionCount, "Unknown time");
    }

    @Override
    public String toString() {
        return "Quiz - " + savedAt
                + " | Answered " + answeredCount + "/" + questionCount;
    }
}