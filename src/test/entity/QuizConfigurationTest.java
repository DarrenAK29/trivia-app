package entity;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.QuizConfiguration.Difficulty;
import entity.QuizConfiguration.Encoding;
import entity.QuizConfiguration.QuestionType;
import org.junit.jupiter.api.Test;

class QuizConfigurationTest {

    private static QuizConfiguration withCount(int questionCount) {
        return new QuizConfiguration(questionCount, null,
                Difficulty.ANY, QuestionType.ANY, Encoding.DEFAULT);
    }

    private static QuizConfiguration withCategory(Integer categoryId) {
        return new QuizConfiguration(10, categoryId,
                Difficulty.ANY, QuestionType.ANY, Encoding.DEFAULT);
    }

    @Test
    void acceptsOneAndFiftyQuestions() {
        assertDoesNotThrow(() -> withCount(1));
        assertDoesNotThrow(() -> withCount(50));
    }

    @Test
    void rejectsZeroQuestions() {
        assertThrows(IllegalArgumentException.class, () -> withCount(0));
    }

    @Test
    void rejectsMoreThanFiftyQuestions() {
        assertThrows(IllegalArgumentException.class, () -> withCount(51));
    }

    @Test
    void rejectsNonPositiveCategory() {
        assertThrows(IllegalArgumentException.class, () -> withCategory(0));
        assertThrows(IllegalArgumentException.class, () -> withCategory(-5));
    }

    @Test
    void nullCategoryMeansAnyCategory() {
        assertNull(withCategory(null).categoryId());
    }

    @Test
    void difficultiesHaveReadableNames() {
        assertEquals("Any Difficulty", Difficulty.ANY.getDisplayName());
        assertEquals("Hard", Difficulty.HARD.getDisplayName());
    }

    @Test
    void olderStoredDifficultiesAreShownAsNames() {
        assertEquals("Hard", Difficulty.displayNameOf("hard"));
        assertEquals("Easy", Difficulty.displayNameOf("Easy"));
        assertEquals("Any Difficulty", Difficulty.displayNameOf(""));
        assertEquals("Any Difficulty", Difficulty.displayNameOf(null));
    }
}
