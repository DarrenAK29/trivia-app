package interface_adapter.quiz;

import java.util.List;

/** UI state for displaying a completed quiz review. */
public record QuizReviewState(
        int score,
        int questionCount,
        List<ReviewQuestionState> questions) {

    public QuizReviewState {
        questions = List.copyOf(questions);
    }
}
