package use_case.quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Question;
import entity.QuizConfiguration;
import entity.QuizConfiguration.Difficulty;
import entity.QuizConfiguration.Encoding;
import entity.QuizConfiguration.QuestionType;
import entity.QuizSession;
import entity.ScoreRecord;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the Take a Quiz use case without Swing, files or the internet. */
class QuizInteractorTest {

    private static final QuizConfiguration CONFIG = new QuizConfiguration(
            3, null, Difficulty.EASY, QuestionType.ANY, Encoding.DEFAULT);

    /** Q1 answer: 0 (Mars). Q2 answer: 1 ("4"). Q3 answer: 0 (True). */
    private static ArrayList<Question> threeQuestions() {
        return new ArrayList<>(List.of(
                new Question("Which planet is red?",
                        new ArrayList<>(List.of("Mars", "Venus", "Earth")), 0),
                new Question("2 + 2 = ?", new ArrayList<>(List.of("3", "4")), 1),
                new Question("The sky is blue.", new ArrayList<>(List.of("True", "False")), 0)));
    }

    /** Keeps the active session and saved quizzes in memory instead of on disk. */
    private static class FakeSessionStorage implements QuizSessionDataAccessInterface {
        QuizSession active;
        final Map<String, QuizSession> saved = new HashMap<>();
        final List<String> deleted = new ArrayList<>();
        List<SavedQuizSummary> summaries = List.of();

        @Override
        public QuizSession loadSession() {
            if (active == null) {
                throw new IllegalStateException("No active quiz.");
            }
            return active;
        }

        @Override
        public void saveSession(QuizSession session) {
            active = session;
        }

        @Override
        public void saveProgress(QuizSession session) {
            saved.put(session.getId(), session);
        }

        @Override
        public QuizSession loadSavedSession(String id) {
            return saved.get(id);
        }

        @Override
        public List<SavedQuizSummary> listSavedSessions() {
            return summaries;
        }

        @Override
        public void deleteSavedSession(String id) {
            deleted.add(id);
        }
    }

    private static class FakePresenter implements QuizOutputBoundary {
        QuizOutputData last;
        int calls;

        @Override
        public void present(QuizOutputData output) {
            last = output;
            calls++;
        }
    }

    private ArrayList<Question> questionsToReturn;
    private QuizConfiguration requestedConfig;
    private FakeSessionStorage sessions;
    private FakePresenter presenter;
    private List<ScoreRecord> savedScores;
    private QuizInteractor interactor;

    @BeforeEach
    void setUp() {
        questionsToReturn = threeQuestions();
        sessions = new FakeSessionStorage();
        presenter = new FakePresenter();
        savedScores = new ArrayList<>();
        QuestionDataAccessInterface questionSource = config -> {
            requestedConfig = config;
            return questionsToReturn;
        };
        interactor = new QuizInteractor(sessions, questionSource, presenter, savedScores::add);
    }

    private List<Integer> selectedChoices() {
        List<Integer> choices = new ArrayList<>();
        for (QuestionOutputData question : presenter.last.questions()) {
            choices.add(question.selectedChoice());
        }
        return choices;
    }

    @Test
    void startingAQuizShowsTheFirstQuestionWithNothingAnswered() {
        interactor.startNewQuiz(CONFIG);

        assertSame(CONFIG, requestedConfig);
        assertTrue(presenter.last.inQuiz());
        assertEquals(0, presenter.last.currentIndex());
        assertEquals("Which planet is red?", presenter.last.questions().get(0).text());
        assertEquals(List.of("Mars", "Venus", "Earth"), presenter.last.questions().get(0).choices());
        assertEquals(List.of(-1, -1, -1), selectedChoices());
        assertNull(presenter.last.submission());
    }

    @Test
    void noQuestionsMeansNoQuizStarts() {
        questionsToReturn = new ArrayList<>();

        assertThrows(IllegalStateException.class, () -> interactor.startNewQuiz(CONFIG));
        assertEquals(0, presenter.calls);
        assertNull(sessions.active);
    }

    @Test
    void nextKeepsTheAnswerAndMovesToTheNextQuestion() {
        interactor.startNewQuiz(CONFIG);

        interactor.nextQuestion(new QuizInputData(2));

        assertEquals(1, presenter.last.currentIndex());
        assertEquals(List.of(2, -1, -1), selectedChoices());
    }

    @Test
    void previousKeepsAnswersOnBothQuestions() {
        interactor.startNewQuiz(CONFIG);
        interactor.nextQuestion(new QuizInputData(2));

        interactor.previousQuestion(new QuizInputData(1));

        assertEquals(0, presenter.last.currentIndex());
        assertEquals(List.of(2, 1, -1), selectedChoices());
    }

    @Test
    void navigationStopsAtTheFirstAndLastQuestions() {
        interactor.startNewQuiz(CONFIG);
        interactor.previousQuestion(new QuizInputData(-1));
        assertEquals(0, presenter.last.currentIndex());

        interactor.nextQuestion(new QuizInputData(-1));
        interactor.nextQuestion(new QuizInputData(-1));
        interactor.nextQuestion(new QuizInputData(-1));
        assertEquals(2, presenter.last.currentIndex());
    }

    @Test
    void rejectsAnAnswerThatIsNotOneOfTheChoices() {
        interactor.startNewQuiz(CONFIG);

        assertThrows(IllegalArgumentException.class,
                () -> interactor.nextQuestion(new QuizInputData(7)));
    }

    @Test
    void submittingWithUnansweredQuestionsWarnsAndRecordsNothing() {
        interactor.startNewQuiz(CONFIG);

        interactor.submitQuiz(new QuizInputData(0));

        QuizSubmissionData submission = presenter.last.submission();
        assertEquals(2, submission.unansweredCount());
        assertTrue(presenter.last.inQuiz());
        assertTrue(savedScores.isEmpty());
        assertTrue(sessions.deleted.isEmpty());
    }

    @Test
    void submittingACompleteQuizGradesItAndRecordsTheScore() {
        interactor.startNewQuiz(CONFIG);
        interactor.nextQuestion(new QuizInputData(0));
        interactor.nextQuestion(new QuizInputData(0));

        interactor.submitQuiz(new QuizInputData(0));

        QuizSubmissionData submission = presenter.last.submission();
        assertEquals(0, submission.unansweredCount());
        assertEquals(2, submission.score());
        assertEquals(3, submission.questionCount());
        assertEquals(List.of("1", "3"), submission.correctQuestionNumbers());
        assertEquals(List.of("2"), submission.incorrectQuestionNumbers());
        assertEquals(List.of(new ScoreRecord("Any Category", "Easy", 2, 3)), savedScores);
    }

    @Test
    void scoresAreSavedWithTheTopicAndDifficultyNames() {
        interactor.startNewQuiz(new QuizConfiguration(
                3, 19, Difficulty.HARD, QuestionType.ANY, Encoding.DEFAULT));
        interactor.nextQuestion(new QuizInputData(0));
        interactor.nextQuestion(new QuizInputData(1));

        interactor.submitQuiz(new QuizInputData(0));

        assertEquals(List.of(new ScoreRecord("Mathematics", "Hard", 3, 3)), savedScores);
    }

    @Test
    void submittingACompleteQuizRemovesItsSavedCopy() {
        interactor.startNewQuiz(CONFIG);
        String id = sessions.active.getId();
        interactor.nextQuestion(new QuizInputData(0));
        interactor.nextQuestion(new QuizInputData(1));

        interactor.submitQuiz(new QuizInputData(0));

        assertEquals(List.of(id), sessions.deleted);
    }

    @Test
    void saveAndExitStoresProgressAndLeavesTheQuiz() {
        interactor.startNewQuiz(CONFIG);
        interactor.nextQuestion(new QuizInputData(1));

        interactor.exitQuiz(new QuizInputData(0));

        QuizSession saved = sessions.saved.get(sessions.active.getId());
        assertEquals(1, saved.getCurIndex());
        assertEquals(1, saved.getSelectedChoice(0));
        assertEquals(0, saved.getSelectedChoice(1));
        assertEquals(-1, saved.getSelectedChoice(2));
        assertFalse(presenter.last.inQuiz());
        assertTrue(presenter.last.exiting());
        assertTrue(savedScores.isEmpty());
    }

    @Test
    void resumingASavedQuizRestoresAnswersAndPosition() {
        interactor.startNewQuiz(CONFIG);
        String id = sessions.active.getId();
        interactor.nextQuestion(new QuizInputData(1));
        interactor.exitQuiz(new QuizInputData(0));

        interactor.resumeQuiz(id);

        assertTrue(presenter.last.inQuiz());
        assertEquals(1, presenter.last.currentIndex());
        assertEquals(List.of(1, 0, -1), selectedChoices());
    }

    @Test
    void savedQuizListComesFromStorage() {
        sessions.summaries = List.of(new SavedQuizSummary("id-1", "Any", "easy", 1, 3));

        assertEquals(sessions.summaries, interactor.listSavedQuizzes());
    }
}
