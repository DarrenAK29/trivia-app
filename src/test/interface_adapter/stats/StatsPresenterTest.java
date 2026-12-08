package interface_adapter.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.stats.StatsOutputData;
import use_case.stats.StatsOutputData.ScoreRow;

/** Tests the text the statistics screen shows. */
class StatsPresenterTest {

    private StatsViewModel viewModel;
    private StatsPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new StatsViewModel();
        presenter = new StatsPresenter(viewModel);
    }

    private static StatsOutputData threeQuizzes() {
        return new StatsOutputData(
                List.of(new ScoreRow("Music", "hard", 4, 4, 100.0),
                        new ScoreRow("Music", "hard", 2, 4, 50.0),
                        new ScoreRow("History", "easy", 0, 2, 0.0)),
                3, 50.0, Map.of("Music", 75.0, "History", 0.0));
    }

    @Test
    void summaryShowsQuizzesPlayedAndAverage() {
        presenter.presentStats(threeQuizzes());

        assertEquals("Quizzes played: 3   |   Average: 50%", viewModel.getState().summary());
    }

    @Test
    void topScoresAreNumberedWithTopicDifficultyAndPercent() {
        presenter.presentStats(threeQuizzes());

        assertEquals(List.of(
                "1. Music (hard): 4/4 (100%)",
                "2. Music (hard): 2/4 (50%)",
                "3. History (easy): 0/2 (0%)"), viewModel.getState().topScores());
    }

    @Test
    void topicAveragesAreListedAlphabetically() {
        presenter.presentStats(threeQuizzes());

        assertEquals(List.of("History: 0%", "Music: 75%"), viewModel.getState().categoryAverages());
    }

    @Test
    void noQuizzesShowsTheMessageAndEmptyLists() {
        presenter.presentNoStats("No quizzes played yet.");

        StatsViewState state = viewModel.getState();
        assertEquals("No quizzes played yet.", state.summary());
        assertTrue(state.topScores().isEmpty());
        assertTrue(state.categoryAverages().isEmpty());
    }

    @Test
    void viewIsNotifiedWhenStatsChange() {
        StatsViewState[] seen = new StatsViewState[1];
        viewModel.addPropertyChangeListener(event -> seen[0] = (StatsViewState) event.getNewValue());

        presenter.presentStats(threeQuizzes());

        assertEquals(viewModel.getState(), seen[0]);
    }
}
