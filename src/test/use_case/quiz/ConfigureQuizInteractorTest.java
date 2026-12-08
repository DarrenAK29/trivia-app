package use_case.quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import entity.QuizConfiguration;
import entity.QuizConfiguration.Difficulty;
import entity.QuizConfiguration.Encoding;
import entity.QuizConfiguration.QuestionType;
import org.junit.jupiter.api.Test;

class ConfigureQuizInteractorTest {

    /** Records what the interactor saves instead of writing a file. */
    private static class FakeConfigStorage implements QuizConfigFileDataAccessInterface {
        QuizConfiguration saved;
        int saveCount;

        @Override
        public void saveConfig(QuizConfiguration config) {
            saved = config;
            saveCount++;
        }

        @Override
        public QuizConfiguration loadConfig() {
            return saved;
        }
    }

    @Test
    void executeSavesTheChosenSettings() {
        FakeConfigStorage storage = new FakeConfigStorage();
        QuizConfiguration config = new QuizConfiguration(
                5, 9, Difficulty.EASY, QuestionType.MULTIPLE_CHOICE, Encoding.DEFAULT);

        new ConfigureQuizInteractor(storage).execute(config);

        assertSame(config, storage.saved);
        assertEquals(1, storage.saveCount);
    }

    @Test
    void savingAgainReplacesThePreviousSettings() {
        FakeConfigStorage storage = new FakeConfigStorage();
        ConfigureQuizInteractor interactor = new ConfigureQuizInteractor(storage);
        QuizConfiguration first = new QuizConfiguration(
                5, 9, Difficulty.EASY, QuestionType.MULTIPLE_CHOICE, Encoding.DEFAULT);
        QuizConfiguration second = new QuizConfiguration(
                20, null, Difficulty.HARD, QuestionType.TRUE_FALSE, Encoding.DEFAULT);

        interactor.execute(first);
        interactor.execute(second);

        assertSame(second, storage.loadConfig());
        assertEquals(2, storage.saveCount);
    }
}
