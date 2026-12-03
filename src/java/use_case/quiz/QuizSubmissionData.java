
package use_case.quiz;

import java.util.List;

/** A submission attempt: incomplete when unansweredCount > 0. */
public record QuizSubmissionData(
        int unansweredCount,
        int score,
        int questionCount,
        List<String> correctQuestionNumbers,
        List<String> incorrectQuestionNumbers,
        List<ReviewQuestionOutputData> reviewQuestions) {

    public QuizSubmissionData {
        correctQuestionNumbers = List.copyOf(correctQuestionNumbers);
        incorrectQuestionNumbers = List.copyOf(incorrectQuestionNumbers);
        reviewQuestions = List.copyOf(reviewQuestions);
    }

    // Keep existing five-argument constructor calls working.
    public QuizSubmissionData(
            int unansweredCount,
            int score,
            int questionCount,
            List<String> correctQuestionNumbers,
            List<String> incorrectQuestionNumbers) {
        this(unansweredCount, score, questionCount,
                correctQuestionNumbers, incorrectQuestionNumbers, List.of());
    }
}
