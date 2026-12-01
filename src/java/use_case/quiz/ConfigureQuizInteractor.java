package use_case.quiz;

import entity.QuizConfiguration;

public final class ConfigureQuizInteractor
        implements ConfigureQuizInputBoundary {

    private final QuizConfigFileDataAccessInterface quizConfigFileDataAccessInterface;

    public ConfigureQuizInteractor(
            QuizConfigFileDataAccessInterface quizConfigFileDataAccessInterface) {

        this.quizConfigFileDataAccessInterface = quizConfigFileDataAccessInterface;
    }

    @Override
    public void execute(QuizConfiguration config) {
        quizConfigFileDataAccessInterface.saveConfig(config);
    }
}
