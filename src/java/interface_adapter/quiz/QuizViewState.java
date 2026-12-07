
package interface_adapter.quiz;

import use_case.quiz.QuizSubmissionData;

import java.util.List;

/** Immutable state consumed by the UI. */
public record QuizViewState(
        boolean inQuiz,
        int currentIndex,
        List<QuizQuestionState> questions,
        String message,
        QuizReviewState review,
        QuizSubmissionData submissionData) {

    public QuizViewState {
        questions = List.copyOf(questions);
    }

    // Preserve existing constructor calls.
    public QuizViewState(
            boolean inQuiz,
            int currentIndex,
            List<QuizQuestionState> questions,
            String message,
            QuizSubmissionData submissionData) {
        this(inQuiz, currentIndex, questions, message, null, submissionData);
    }

    public static QuizViewState home() {
        return new QuizViewState(false, 0, List.of(), null, null, null);
    }
}
