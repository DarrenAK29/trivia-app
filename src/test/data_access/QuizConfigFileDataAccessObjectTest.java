package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.QuizConfiguration;
import entity.QuizConfiguration.Difficulty;
import entity.QuizConfiguration.Encoding;
import entity.QuizConfiguration.QuestionType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class QuizConfigFileDataAccessObjectTest {

    private static final QuizConfiguration DEFAULTS = new QuizConfiguration(
            10, null, Difficulty.ANY, QuestionType.ANY, Encoding.DEFAULT);

    @TempDir
    Path tempDir;

    private String settingsFile() {
        return tempDir.resolve("quizsettings.txt").toString();
    }

    @Test
    void missingFileGivesDefaultSettings() {
        assertEquals(DEFAULTS, new QuizConfigFileDataAccessObject(settingsFile()).loadConfig());
    }

    @Test
    void emptyFileGivesDefaultSettings() throws IOException {
        Files.writeString(Path.of(settingsFile()), "");

        assertEquals(DEFAULTS, new QuizConfigFileDataAccessObject(settingsFile()).loadConfig());
    }

    @Test
    void savedSettingsLoadBackUnchanged() {
        QuizConfiguration config = new QuizConfiguration(
                25, 9, Difficulty.HARD, QuestionType.TRUE_FALSE, Encoding.DEFAULT);
        QuizConfigFileDataAccessObject storage = new QuizConfigFileDataAccessObject(settingsFile());

        storage.saveConfig(config);

        assertEquals(config, storage.loadConfig());
    }

    @Test
    void anyCategoryLoadsBackAsAnyCategory() {
        QuizConfiguration config = new QuizConfiguration(
                7, null, Difficulty.EASY, QuestionType.MULTIPLE_CHOICE, Encoding.DEFAULT);
        QuizConfigFileDataAccessObject storage = new QuizConfigFileDataAccessObject(settingsFile());

        storage.saveConfig(config);

        assertEquals(config, storage.loadConfig());
    }

    @Test
    void everyDifficultyAndQuestionTypeLoadsBack() {
        QuizConfigFileDataAccessObject storage = new QuizConfigFileDataAccessObject(settingsFile());

        for (Difficulty difficulty : Difficulty.values()) {
            for (QuestionType type : QuestionType.values()) {
                QuizConfiguration config = new QuizConfiguration(
                        10, 12, difficulty, type, Encoding.DEFAULT);
                storage.saveConfig(config);
                assertEquals(config, storage.loadConfig(), difficulty + " / " + type);
            }
        }
    }

    @Test
    void settingsSurviveARestart() {
        QuizConfiguration config = new QuizConfiguration(
                3, 21, Difficulty.MEDIUM, QuestionType.MULTIPLE_CHOICE, Encoding.DEFAULT);
        new QuizConfigFileDataAccessObject(settingsFile()).saveConfig(config);

        QuizConfigFileDataAccessObject afterRestart = new QuizConfigFileDataAccessObject(settingsFile());

        assertEquals(config, afterRestart.loadConfig());
    }

    @Test
    void savingAgainOverwritesTheOldSettings() {
        QuizConfigFileDataAccessObject storage = new QuizConfigFileDataAccessObject(settingsFile());
        QuizConfiguration newer = new QuizConfiguration(
                40, 17, Difficulty.HARD, QuestionType.ANY, Encoding.DEFAULT);

        storage.saveConfig(DEFAULTS);
        storage.saveConfig(newer);

        assertEquals(newer, storage.loadConfig());
    }
}
