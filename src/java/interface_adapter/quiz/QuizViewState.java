
package interface_adapter.quiz;

import java.util.List;

/** Immutable state consumed by the UI. */
public record QuizViewState(
        boolean inQuiz,
        int currentIndex,
        List<QuizQuestionState> questions,
        String message,
        QuizReviewState review) {

    public QuizViewState {
        questions = List.copyOf(questions);
    }

    // Preserve existing constructor calls.
    public QuizViewState(
            boolean inQuiz,
            int currentIndex,
            List<QuizQuestionState> questions,
            String message) {
        this(inQuiz, currentIndex, questions, message, null);
    }

    public static QuizViewState home() {
        return new QuizViewState(false, 0, List.of(), null, null);
    }
}
