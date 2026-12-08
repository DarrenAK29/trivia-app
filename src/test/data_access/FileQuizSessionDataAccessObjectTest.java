package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Question;
import entity.Quiz;
import entity.QuizSession;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.quiz.SavedQuizSummary;

class FileQuizSessionDataAccessObjectTest {

    @TempDir
    Path tempDir;

    private Path savedQuizzes() {
        return tempDir.resolve("saved-quizzes");
    }

    private static QuizSession sessionWith(int[] answers, int currentIndex) {
        ArrayList<Question> questions = new ArrayList<>(List.of(
                new Question("Which planet is red?",
                        new ArrayList<>(List.of("Mars", "Venus", "Earth")), 0),
                new Question("2 + 2 = ?", new ArrayList<>(List.of("3", "4")), 1),
                new Question("The sky is blue.", new ArrayList<>(List.of("True", "False")), 0)));
        Quiz quiz = new Quiz("medium", questions, "9", "Any");
        return new QuizSession(quiz, answers, currentIndex, UUID.randomUUID().toString());
    }

    @Test
    void loadingBeforeAQuizIsStartedFails() {
        FileQuizSessionDataAccessObject storage = new FileQuizSessionDataAccessObject(savedQuizzes());

        assertThrows(IllegalStateException.class, storage::loadSession);
    }

    @Test
    void activeSessionCanBeLoadedBack() {
        FileQuizSessionDataAccessObject storage = new FileQuizSessionDataAccessObject(savedQuizzes());
        QuizSession session = sessionWith(new int[] {-1, -1, -1}, 0);

        storage.saveSession(session);

        assertSame(session, storage.loadSession());
    }

    @Test
    void savedQuizSurvivesARestart() {
        QuizSession session = sessionWith(new int[] {2, 1, -1}, 1);
        new FileQuizSessionDataAccessObject(savedQuizzes()).saveProgress(session);

        FileQuizSessionDataAccessObject afterRestart = new FileQuizSessionDataAccessObject(savedQuizzes());
        QuizSession restored = afterRestart.loadSavedSession(session.getId());

        assertEquals(session.getId(), restored.getId());
        assertEquals(1, restored.getCurIndex());
        assertEquals(2, restored.getSelectedChoice(0));
        assertEquals(1, restored.getSelectedChoice(1));
        assertEquals(-1, restored.getSelectedChoice(2));
        assertEquals(session.getQuiz().getQuestions(), restored.getQuiz().getQuestions());
        assertEquals("9", restored.getQuiz().getCategory());
        assertEquals("medium", restored.getQuiz().getDifficultyLevel());
    }

    @Test
    void savedQuizListShowsHowManyQuestionsWereAnswered() {
        FileQuizSessionDataAccessObject storage = new FileQuizSessionDataAccessObject(savedQuizzes());
        QuizSession session = sessionWith(new int[] {2, 1, -1}, 1);

        storage.saveProgress(session);
        List<SavedQuizSummary> saved = storage.listSavedSessions();

        assertEquals(1, saved.size());
        assertEquals(session.getId(), saved.get(0).id());
        assertEquals(2, saved.get(0).answeredCount());
        assertEquals(3, saved.get(0).questionCount());
    }

    @Test
    void savedQuizListIsEmptyBeforeAnythingIsSaved() {
        FileQuizSessionDataAccessObject storage = new FileQuizSessionDataAccessObject(savedQuizzes());

        assertTrue(storage.listSavedSessions().isEmpty());
    }

    @Test
    void savingTheSameQuizAgainUpdatesIt() {
        FileQuizSessionDataAccessObject storage = new FileQuizSessionDataAccessObject(savedQuizzes());
        QuizSession session = sessionWith(new int[] {-1, -1, -1}, 0);
        storage.saveProgress(session);

        session.editSelectedChoices(0, 0);
        session.nextQuestion();
        storage.saveProgress(session);

        assertEquals(1, storage.listSavedSessions().size());
        QuizSession restored = storage.loadSavedSession(session.getId());
        assertEquals(0, restored.getSelectedChoice(0));
        assertEquals(1, restored.getCurIndex());
    }

    @Test
    void deletingASavedQuizRemovesItFromTheList() {
        FileQuizSessionDataAccessObject storage = new FileQuizSessionDataAccessObject(savedQuizzes());
        QuizSession session = sessionWith(new int[] {0, -1, -1}, 0);
        storage.saveProgress(session);

        storage.deleteSavedSession(session.getId());

        assertTrue(storage.listSavedSessions().isEmpty());
    }

    @Test
    void rejectsIdsThatCouldPointOutsideTheSaveFolder() {
        FileQuizSessionDataAccessObject storage = new FileQuizSessionDataAccessObject(savedQuizzes());

        assertThrows(IllegalArgumentException.class, () -> storage.deleteSavedSession("../scores"));
    }
}
