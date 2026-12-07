package app;

import data_access.*;

import interface_adapter.quiz.ConfigureQuizController;
import interface_adapter.quiz.ConfigureQuizPresenter;
import interface_adapter.quiz.ConfigureQuizViewModel;
import interface_adapter.quiz.QuizController;
import interface_adapter.quiz.QuizPresenter;
import interface_adapter.quiz.QuizViewModel;

import interface_adapter.stats.StatsController;
import interface_adapter.stats.StatsPresenter;
import interface_adapter.stats.StatsViewModel;

import use_case.quiz.*;

import use_case.stats.StatsInteractor;

import view.ConfigureQuizView;
import view.HomeView;
import view.StatsView;

/**
 * Composition root: the only place where all architectural layers are wired.
 */
public final class Main {

    public static void main(String[] args) {
        QuizSessionDataAccessInterface sessions =
                new FileQuizSessionDataAccessObject(
                        java.nio.file.Path.of("saved-quizzes")
                );

        QuestionDataAccessInterface questionDataAccess = new OpenTriviaApiDataAccessObject();

        QuizViewModel quizViewModel = new QuizViewModel();

        QuizOutputBoundary quizPresenter = new QuizPresenter(quizViewModel);

        FileScoreDataAccessObject scores = new FileScoreDataAccessObject("scores.txt");

        QuizConfigFileDataAccessInterface quizSettings = new QuizConfigFileDataAccessObject("quizsettings.txt");

        QuizInputBoundary quizInteractor = new QuizInteractor(sessions, questionDataAccess, quizPresenter, scores);

        QuizController quizController = new QuizController(quizInteractor);

        ConfigureQuizViewModel configureViewModel = new ConfigureQuizViewModel();

        ConfigureQuizInputBoundary configureInteractor = new ConfigureQuizInteractor(
                quizSettings
        );

        ConfigureQuizController configureController = new ConfigureQuizController(configureInteractor);

        StatsViewModel statsViewModel = new StatsViewModel();

        StatsController statsController =
                new StatsController(
                        new StatsInteractor(
                                scores,
                                new StatsPresenter(statsViewModel)
                        )
                );

        StatsView statsView = new StatsView(statsController, statsViewModel);
        ConfigureQuizView configureQuizView = new ConfigureQuizView(configureController, configureViewModel, quizController, quizViewModel, quizSettings);

        new HomeView(statsView, configureQuizView, quizController, quizViewModel, quizSettings);
    }
}
