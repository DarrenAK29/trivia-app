package interface_adapter.quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.quiz.QuestionOutputData;
import use_case.quiz.QuizOutputData;
import use_case.quiz.QuizSubmissionData;
import use_case.quiz.ReviewQuestionOutputData;

/** Tests the results screen state the presenter builds after a complete submission. */
class QuizReviewPresenterTest {

    private static final List<QuestionOutputData> QUESTIONS = List.of(
            new QuestionOutputData("Which planet is red?", List.of("Mars", "Venus"), 0),
            new QuestionOutputData("2 + 2 = ?", List.of("3", "4"), 0));

    private static final QuizSubmissionData COMPLETE = new QuizSubmissionData(
            0, 1, 2, List.of("1"), List.of("2"), List.of(
                    new ReviewQuestionOutputData("Which planet is red?", List.of("Mars", "Venus"), 0, 0),
                    new ReviewQuestionOutputData("2 + 2 = ?", List.of("3", "4"), 0, 1)));

    private QuizViewModel viewModel;

    @BeforeEach
    void setUp() {
        viewModel = new QuizViewModel();
        new QuizPresenter(viewModel).present(new QuizOutputData(true, 1, QUESTIONS, COMPLETE, false));
    }

    @Test
    void resultsScreenShowsTheScore() {
        QuizReviewState review = viewModel.getState().review();

        assertNotNull(review);
        assertEquals(1, review.score());
        assertEquals(2, review.questionCount());
        assertEquals(2, review.questions().size());
    }

    @Test
    void correctAnswerIsShownAsText() {
        ReviewQuestionState first = viewModel.getState().review().questions().get(0);

        assertEquals("Which planet is red?", first.question());
        assertEquals("Mars", first.selectedAnswer());
        assertEquals("Mars", first.correctAnswer());
        assertTrue(first.correct());
    }

    @Test
    void wrongAnswerIsShownNextToTheCorrectOne() {
        ReviewQuestionState second = viewModel.getState().review().questions().get(1);

        assertEquals("2 + 2 = ?", second.question());
        assertEquals("3", second.selectedAnswer());
        assertEquals("4", second.correctAnswer());
        assertFalse(second.correct());
    }

    @Test
    void incompleteSubmissionHasNoResultsScreen() {
        QuizSubmissionData incomplete = new QuizSubmissionData(1, 0, 2, List.of(), List.of());

        new QuizPresenter(viewModel).present(new QuizOutputData(true, 1, QUESTIONS, incomplete, false));

        assertNull(viewModel.getState().review());
    }
}
