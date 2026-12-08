package interface_adapter.quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.quiz.QuestionOutputData;
import use_case.quiz.QuizOutputData;
import use_case.quiz.QuizSubmissionData;

/** Tests how the presenter turns quiz output into screen state. */
class QuizPresenterTest {

    private static final List<QuestionOutputData> QUESTIONS = List.of(
            new QuestionOutputData("Which planet is red?", List.of("Mars", "Venus"), 0),
            new QuestionOutputData("2 + 2 = ?", List.of("3", "4"), -1));

    private QuizViewModel viewModel;
    private QuizPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new QuizViewModel();
        presenter = new QuizPresenter(viewModel);
    }

    @Test
    void showsTheCurrentQuestionAndSelectedAnswers() {
        presenter.present(new QuizOutputData(true, 1, QUESTIONS, null, false));

        QuizViewState state = viewModel.getState();
        assertTrue(state.inQuiz());
        assertEquals(1, state.currentIndex());
        assertEquals("2 + 2 = ?", state.questions().get(1).text());
        assertEquals(List.of("3", "4"), state.questions().get(1).choices());
        assertEquals(0, state.questions().get(0).selectedChoice());
        assertEquals(-1, state.questions().get(1).selectedChoice());
        assertNull(state.message());
        assertNull(state.review());
    }

    @Test
    void incompleteSubmissionShowsAWarningAndNoResults() {
        QuizSubmissionData incomplete = new QuizSubmissionData(1, 0, 2, List.of(), List.of());

        presenter.present(new QuizOutputData(true, 1, QUESTIONS, incomplete, false));

        QuizViewState state = viewModel.getState();
        assertEquals("You have 1 unanswered questions left!", state.message());
        assertEquals(1, state.submissionData().unansweredCount());
        assertNull(state.review());
        assertTrue(state.inQuiz());
    }

    @Test
    void exitingLeavesTheQuizScreen() {
        presenter.present(new QuizOutputData(false, 1, QUESTIONS, null, true));

        assertFalse(viewModel.getState().inQuiz());
    }

    @Test
    void viewIsNotifiedWhenTheStateChanges() {
        QuizViewState[] seen = new QuizViewState[1];
        viewModel.addPropertyChangeListener(event -> seen[0] = (QuizViewState) event.getNewValue());

        presenter.present(new QuizOutputData(true, 0, QUESTIONS, null, false));

        assertEquals(viewModel.getState(), seen[0]);
    }
}
