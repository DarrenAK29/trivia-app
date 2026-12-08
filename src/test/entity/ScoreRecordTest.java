package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ScoreRecordTest {

    @Test
    void percentIsScoreOutOfTotal() {
        assertEquals(75.0, new ScoreRecord("Music", "hard", 3, 4).getPercent(), 0.001);
        assertEquals(100.0, new ScoreRecord("Music", "hard", 4, 4).getPercent(), 0.001);
        assertEquals(0.0, new ScoreRecord("Music", "hard", 0, 4).getPercent(), 0.001);
    }

    @Test
    void rejectsAQuizWithNoQuestions() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreRecord("Music", "hard", 0, 0));
    }

    @Test
    void rejectsAScoreAboveTheTotal() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreRecord("Music", "hard", 5, 4));
    }

    @Test
    void rejectsANegativeScore() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreRecord("Music", "hard", -1, 4));
    }
}
