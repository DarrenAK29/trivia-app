package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuizResultTest {

    private static ArrayList<Question> questions() {
        return new ArrayList<>(List.of(
                new Question("Which planet is red?",
                        new ArrayList<>(List.of("Mars", "Venus", "Earth")), 0),
                new Question("2 + 2 = ?", new ArrayList<>(List.of("3", "4")), 1),
                new Question("The sky is blue.", new ArrayList<>(List.of("True", "False")), 0)));
    }

    @Test
    void allCorrectAnswersGiveAFullScore() {
        QuizResult result = new QuizResult(questions(), new int[] {0, 1, 0});

        assertEquals(3, result.getScore());
        assertEquals(3, result.getSize());
        assertEquals(List.of("1", "2", "3"), result.getCorrect());
        assertEquals(List.of(), result.getIncorrect());
        assertEquals(List.of(), result.getUnanswered());
    }

    @Test
    void sortsQuestionsIntoCorrectIncorrectAndUnanswered() {
        QuizResult result = new QuizResult(questions(), new int[] {0, 0, -1});

        assertEquals(1, result.getScore());
        assertEquals(List.of("1"), result.getCorrect());
        assertEquals(List.of("2"), result.getIncorrect());
        assertEquals(List.of("3"), result.getUnanswered());
    }

    @Test
    void noAnswersGiveAZeroScore() {
        QuizResult result = new QuizResult(questions(), new int[] {-1, -1, -1});

        assertEquals(0, result.getScore());
        assertEquals(List.of("1", "2", "3"), result.getUnanswered());
    }
}
