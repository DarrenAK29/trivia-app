package interface_adapter.quiz;

import static org.junit.jupiter.api.Assertions.assertSame;

import entity.QuizConfiguration;
import entity.QuizConfiguration.Difficulty;
import entity.QuizConfiguration.Encoding;
import entity.QuizConfiguration.QuestionType;
import org.junit.jupiter.api.Test;
import use_case.quiz.ConfigureQuizInputBoundary;

class ConfigureQuizControllerTest {

    @Test
    void passesTheSettingsToTheUseCase() {
        QuizConfiguration[] received = new QuizConfiguration[1];
        ConfigureQuizInputBoundary interactor = config -> received[0] = config;
        QuizConfiguration config = new QuizConfiguration(
                15, 23, Difficulty.MEDIUM, QuestionType.ANY, Encoding.DEFAULT);

        new ConfigureQuizController(interactor).configureQuiz(config);

        assertSame(config, received[0]);
    }
}
