package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuizSessionTest {

    private static Quiz threeQuestionQuiz() {
        ArrayList<Question> questions = new ArrayList<>(List.of(
                new Question("Which planet is red?",
                        new ArrayList<>(List.of("Mars", "Venus", "Earth")), 0),
                new Question("2 + 2 = ?", new ArrayList<>(List.of("3", "4")), 1),
                new Question("The sky is blue.", new ArrayList<>(List.of("True", "False")), 0)));
        return new Quiz("easy", questions, "Any", "Any");
    }

    @Test
    void newSessionStartsOnFirstQuestionWithNothingAnswered() {
        QuizSession session = new QuizSession(threeQuestionQuiz(), "id-1");

        assertEquals(0, session.getCurIndex());
        for (int i = 0; i < 3; i++) {
            assertEquals(-1, session.getSelectedChoice(i));
        }
        assertEquals("id-1", session.getId());
    }

    @Test
    void nextQuestionStopsAtTheLastQuestion() {
        QuizSession session = new QuizSession(threeQuestionQuiz(), "id-1");

        session.nextQuestion();
        session.nextQuestion();
        session.nextQuestion();

        assertEquals(2, session.getCurIndex());
    }

    @Test
    void previousQuestionStopsAtTheFirstQuestion() {
        QuizSession session = new QuizSession(threeQuestionQuiz(), "id-1");

        session.nextQuestion();
        session.prevQuestion();
        session.prevQuestion();

        assertEquals(0, session.getCurIndex());
    }

    @Test
    void answersCanBeChangedAndCleared() {
        QuizSession session = new QuizSession(threeQuestionQuiz(), "id-1");

        session.editSelectedChoices(0, 2);
        session.editSelectedChoices(0, 1);
        assertEquals(1, session.getSelectedChoice(0));

        session.editSelectedChoices(0, -1);
        assertEquals(-1, session.getSelectedChoice(0));
    }

    @Test
    void rejectsAnswersThatAreNotOneOfTheChoices() {
        QuizSession session = new QuizSession(threeQuestionQuiz(), "id-1");

        assertThrows(IllegalArgumentException.class, () -> session.editSelectedChoices(0, 3));
        assertThrows(IllegalArgumentException.class, () -> session.editSelectedChoices(0, -2));
    }

    @Test
    void rejectsWrongNumberOfSavedAnswers() {
        assertThrows(IllegalArgumentException.class,
                () -> new QuizSession(threeQuestionQuiz(), new int[] {0, 1}, 0, "id-1"));
    }

    @Test
    void rejectsACurrentQuestionOutsideTheQuiz() {
        assertThrows(IllegalArgumentException.class,
                () -> new QuizSession(threeQuestionQuiz(), new int[] {-1, -1, -1}, 3, "id-1"));
    }

    @Test
    void restoredSessionKeepsItsAnswersAndPosition() {
        int[] answers = {2, -1, 1};
        QuizSession session = new QuizSession(threeQuestionQuiz(), answers, 1, "id-1");
        answers[0] = 0;

        assertEquals(1, session.getCurIndex());
        assertEquals(2, session.getSelectedChoice(0));
        assertEquals(1, session.getSelectedChoice(2));
    }
}
