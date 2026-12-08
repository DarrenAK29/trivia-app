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
        assertEquals("1. Music (hard): 4/4 (100%)", viewModel.getState().topScores().get(0));
        assertEquals(List.of("History: 25%", "Music: 100%"), viewModel.getState().categoryAverages());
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
