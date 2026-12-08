package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.ScoreRecord;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileScoreDataAccessObjectTest {

    @TempDir
    Path tempDir;

    private String scoresFile() {
        return tempDir.resolve("scores.txt").toString();
    }

    @Test
    void noFileMeansNoScores() {
        assertTrue(new FileScoreDataAccessObject(scoresFile()).getAllScores().isEmpty());
    }

    @Test
    void savedScoreIsAvailableRightAway() {
        FileScoreDataAccessObject scores = new FileScoreDataAccessObject(scoresFile());
        ScoreRecord record = new ScoreRecord("Music", "hard", 3, 4);

        scores.saveScore(record);

        assertEquals(List.of(record), scores.getAllScores());
    }

    @Test
    void scoresSurviveARestart() {
        FileScoreDataAccessObject scores = new FileScoreDataAccessObject(scoresFile());
        ScoreRecord first = new ScoreRecord("Music", "hard", 3, 4);
        ScoreRecord second = new ScoreRecord("History", "easy", 5, 10);
        scores.saveScore(first);
        scores.saveScore(second);

        FileScoreDataAccessObject afterRestart = new FileScoreDataAccessObject(scoresFile());

        assertEquals(List.of(first, second), afterRestart.getAllScores());
    }

    @Test
    void newScoresAreAddedToOldOnes() {
        new FileScoreDataAccessObject(scoresFile()).saveScore(new ScoreRecord("Music", "hard", 3, 4));

        FileScoreDataAccessObject nextSession = new FileScoreDataAccessObject(scoresFile());
        nextSession.saveScore(new ScoreRecord("Music", "easy", 1, 2));

        assertEquals(2, new FileScoreDataAccessObject(scoresFile()).getAllScores().size());
    }

    @Test
    void tabsInATopicNameDoNotBreakTheFile() {
        new FileScoreDataAccessObject(scoresFile()).saveScore(new ScoreRecord("Art\tDesign", "easy", 1, 2));

        List<ScoreRecord> loaded = new FileScoreDataAccessObject(scoresFile()).getAllScores();

        assertEquals(List.of(new ScoreRecord("Art Design", "easy", 1, 2)), loaded);
    }

    @Test
    void blankLinesInTheFileAreSkipped() throws IOException {
        Files.writeString(Path.of(scoresFile()), "Music\thard\t3\t4\n\n   \nHistory\teasy\t1\t2\n");

        List<ScoreRecord> loaded = new FileScoreDataAccessObject(scoresFile()).getAllScores();

        assertEquals(2, loaded.size());
    }
}
