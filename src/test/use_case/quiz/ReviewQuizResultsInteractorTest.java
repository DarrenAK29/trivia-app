package use_case.quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Question;
import entity.QuizConfiguration;
import entity.QuizConfiguration.Difficulty;
import entity.QuizConfiguration.Encoding;
import entity.QuizConfiguration.QuestionType;
import entity.QuizSession;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the review data the use case produces when a quiz is submitted. */
class ReviewQuizResultsInteractorTest {

    private static final QuizConfiguration CONFIG = new QuizConfiguration(
            3, null, Difficulty.ANY, QuestionType.ANY, Encoding.DEFAULT);

    /** Q1 answer: 0 (Mars). Q2 answer: 1 ("4"). Q3 answer: 0 (True). */
    private static ArrayList<Question> threeQuestions() {
        return new ArrayList<>(List.of(
                new Question("Which planet is red?",
                        new ArrayList<>(List.of("Mars", "Venus", "Earth")), 0),
                new Question("2 + 2 = ?", new ArrayList<>(List.of("3", "4")), 1),
                new Question("The sky is blue.", new ArrayList<>(List.of("True", "False")), 0)));
    }

    /** Keeps only the active session; saving and resuming are not part of this use case. */
    private static class ActiveSessionOnly implements QuizSessionDataAccessInterface {
        QuizSession active;

        @Override
        public QuizSession loadSession() {
            return active;
        }

        @Override
        public void saveSession(QuizSession session) {
            active = session;
        }

        @Override
        public void saveProgress(QuizSession session) {
        }

        @Override
        public QuizSession loadSavedSession(String id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<SavedQuizSummary> listSavedSessions() {
            return List.of();
        }

        @Override
        public void deleteSavedSession(String id) {
        }
    }

    private QuizOutputData lastOutput;
    private QuizInteractor interactor;

    @BeforeEach
    void setUp() {
        interactor = new QuizInteractor(new ActiveSessionOnly(), config -> threeQuestions(),
                output -> lastOutput = output, record -> { });
        interactor.startNewQuiz(CONFIG);
    }

    /** Answers the three questions in order and submits on the last one. */
    private QuizSubmissionData answerAndSubmit(int first, int second, int third) {
        interactor.nextQuestion(new QuizInputData(first));
        interactor.nextQuestion(new QuizInputData(second));
        interactor.submitQuiz(new QuizInputData(third));
        return lastOutput.submission();
    }

    @Test
    void reviewCoversEveryQuestionInOrder() {
        List<ReviewQuestionOutputData> review = answerAndSubmit(0, 0, 1).reviewQuestions();

        assertEquals(3, review.size());
        assertEquals("Which planet is red?", review.get(0).question());
        assertEquals("2 + 2 = ?", review.get(1).question());
        assertEquals("The sky is blue.", review.get(2).question());
    }

    @Test
    void reviewPairsEachAnswerWithTheCorrectOne() {
        List<ReviewQuestionOutputData> review = answerAndSubmit(0, 0, 1).reviewQuestions();

        assertEquals(0, review.get(0).selectedChoice());
        assertEquals(0, review.get(0).correctChoice());
        assertEquals(0, review.get(1).selectedChoice());
        assertEquals(1, review.get(1).correctChoice());
        assertEquals(1, review.get(2).selectedChoice());
        assertEquals(0, review.get(2).correctChoice());
    }

    @Test
    void reviewIncludesTheAnswerChoices() {
        List<ReviewQuestionOutputData> review = answerAndSubmit(0, 1, 0).reviewQuestions();

        assertEquals(List.of("Mars", "Venus", "Earth"), review.get(0).choices());
        assertEquals(List.of("True", "False"), review.get(2).choices());
    }

    @Test
    void reviewIncludesTheScore() {
        QuizSubmissionData submission = answerAndSubmit(0, 0, 1);

        assertEquals(1, submission.score());
        assertEquals(3, submission.questionCount());
    }

    @Test
    void noReviewIsGivenWhileQuestionsAreUnanswered() {
        interactor.submitQuiz(new QuizInputData(0));

        assertTrue(lastOutput.submission().reviewQuestions().isEmpty());
    }
}
