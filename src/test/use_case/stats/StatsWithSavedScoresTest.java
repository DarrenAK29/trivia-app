package use_case.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import data_access.FileScoreDataAccessObject;
import entity.ScoreRecord;
import interface_adapter.stats.StatsPresenter;
import interface_adapter.stats.StatsViewModel;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Runs the whole View Statistics flow against a real scores file, without the GUI. */
class StatsWithSavedScoresTest {

    @TempDir
    Path tempDir;

    @Test
    void statsIncludeQuizzesFromEarlierSessions() {
        String file = tempDir.resolve("scores.txt").toString();
        FileScoreDataAccessObject earlierSession = new FileScoreDataAccessObject(file);
        earlierSession.saveScore(new ScoreRecord("Music", "hard", 4, 4));
        earlierSession.saveScore(new ScoreRecord("History", "easy", 1, 4));

        StatsViewModel viewModel = new StatsViewModel();
        new StatsInteractor(new FileScoreDataAccessObject(file), new StatsPresenter(viewModel))
                .viewStats();

        assertEquals("Quizzes played: 2   |   Average: 63%", viewModel.getState().summary());
        assertEquals("1. Music (Hard): 4/4 (100%)", viewModel.getState().topScores().get(0));
        assertEquals(List.of("History: 25%", "Music: 100%"), viewModel.getState().categoryAverages());
    }

    @Test
    void olderScoresSavedWithCategoryNumbersShowTopicNames() {
        String file = tempDir.resolve("scores.txt").toString();
        FileScoreDataAccessObject olderVersion = new FileScoreDataAccessObject(file);
        olderVersion.saveScore(new ScoreRecord("19", "hard", 6, 10));
        olderVersion.saveScore(new ScoreRecord("Any", "", 1, 2));

        StatsViewModel viewModel = new StatsViewModel();
        new StatsInteractor(new FileScoreDataAccessObject(file), new StatsPresenter(viewModel))
                .viewStats();

        assertEquals(List.of(
                "1. Mathematics (Hard): 6/10 (60%)",
                "2. Any Category (Any Difficulty): 1/2 (50%)"), viewModel.getState().topScores());
        assertEquals(List.of("Any Category: 50%", "Mathematics: 60%"),
                viewModel.getState().categoryAverages());
    }

    @Test
    void oldAndNewScoresForTheSameTopicAreAveragedTogether() {
        String file = tempDir.resolve("scores.txt").toString();
        FileScoreDataAccessObject scores = new FileScoreDataAccessObject(file);
        scores.saveScore(new ScoreRecord("19", "hard", 2, 4));
        scores.saveScore(new ScoreRecord("Mathematics", "Hard", 4, 4));

        StatsViewModel viewModel = new StatsViewModel();
        new StatsInteractor(scores, new StatsPresenter(viewModel)).viewStats();

        assertEquals(List.of("Mathematics: 75%"), viewModel.getState().categoryAverages());
    }

    @Test
    void refreshingPicksUpANewlyFinishedQuiz() {
        String file = tempDir.resolve("scores.txt").toString();
        FileScoreDataAccessObject scores = new FileScoreDataAccessObject(file);
        StatsViewModel viewModel = new StatsViewModel();
        StatsInteractor interactor = new StatsInteractor(scores, new StatsPresenter(viewModel));

        interactor.viewStats();
        assertEquals("No quizzes played yet.", viewModel.getState().summary());

        scores.saveScore(new ScoreRecord("Music", "easy", 2, 2));
        interactor.viewStats();
        assertEquals("Quizzes played: 1   |   Average: 100%", viewModel.getState().summary());
    }
}
