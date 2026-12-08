package interface_adapter.quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import entity.QuizConfiguration;
import entity.QuizConfiguration.Difficulty;
import entity.QuizConfiguration.Encoding;
import entity.QuizConfiguration.QuestionType;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.quiz.QuizInputBoundary;
import use_case.quiz.QuizInputData;
import use_case.quiz.SavedQuizSummary;

class QuizControllerTest {

    /** Records every request the controller makes. */
    private static class RecordingInteractor implements QuizInputBoundary {
        final List<String> calls = new ArrayList<>();
        QuizConfiguration config;
        String resumedId;

        @Override
        public void startNewQuiz(QuizConfiguration quizConfiguration) {
            config = quizConfiguration;
            calls.add("start");
        }

        @Override
        public void startQuiz() {
            calls.add("show");
        }

        @Override
        public void nextQuestion(QuizInputData input) {
            calls.add("next " + input.selectedChoice());
        }

        @Override
        public void previousQuestion(QuizInputData input) {
            calls.add("previous " + input.selectedChoice());
        }

        @Override
        public void submitQuiz(QuizInputData input) {
            calls.add("submit " + input.selectedChoice());
        }

        @Override
        public void exitQuiz(QuizInputData input) {
            calls.add("exit " + input.selectedChoice());
        }

        @Override
        public List<SavedQuizSummary> listSavedQuizzes() {
            return List.of(new SavedQuizSummary("id-1", "Any", "easy", 2, 5));
        }

        @Override
        public void resumeQuiz(String id) {
            resumedId = id;
        }
    }

    private RecordingInteractor interactor;
    private QuizController controller;

    @BeforeEach
    void setUp() {
        interactor = new RecordingInteractor();
        controller = new QuizController(interactor);
    }

    @Test
    void newQuizPassesTheSettingsToTheUseCase() {
        QuizConfiguration config = new QuizConfiguration(
                5, null, Difficulty.ANY, QuestionType.ANY, Encoding.DEFAULT);

        controller.newQuiz(config);

        assertSame(config, interactor.config);
    }

    @Test
    void buttonsSendTheSelectedAnswer() {
        controller.nextQuestion(2);
        controller.previousQuestion(-1);
        controller.submitQuiz(0);
        controller.exitQuiz(1);

        assertEquals(List.of("next 2", "previous -1", "submit 0", "exit 1"), interactor.calls);
    }

    @Test
    void resumePassesTheChosenQuiz() {
        controller.resumeQuiz("id-1");

        assertEquals("id-1", interactor.resumedId);
        assertEquals(1, controller.listSavedQuizzes().size());
    }
}
