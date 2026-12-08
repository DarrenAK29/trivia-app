package interface_adapter.quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.quiz.QuizSubmissionData;

class QuizResultTextFormatterTest {

    @Test
    void incompleteQuizSaysHowManyQuestionsAreLeft() {
        String message = QuizResultTextFormatter.format(
                new QuizSubmissionData(3, 0, 5, List.of(), List.of()));

        assertEquals("You have 3 unanswered questions left!", message);
    }

    @Test
    void completeQuizListsRightAndWrongQuestionsAndTheScore() {
        String message = QuizResultTextFormatter.format(
                new QuizSubmissionData(0, 2, 3, List.of("1", "3"), List.of("2")));

        assertTrue(message.contains("You correctly answered questions 1, 3"));
        assertTrue(message.contains("You incorrectly answered questions 2"));
        assertTrue(message.contains("Your score is 2/3"));
    }

    @Test
    void perfectScoreDoesNotMentionWrongAnswers() {
        String message = QuizResultTextFormatter.format(
                new QuizSubmissionData(0, 2, 2, List.of("1", "2"), List.of()));

        assertFalse(message.contains("incorrectly"));
        assertTrue(message.contains("Your score is 2/2"));
    }
}
