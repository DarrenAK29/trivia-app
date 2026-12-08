package interface_adapter.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import use_case.stats.StatsInputBoundary;

class StatsControllerTest {

    @Test
    void viewStatsAsksTheUseCaseForStatistics() {
        int[] calls = new int[1];
        StatsInputBoundary interactor = () -> calls[0]++;

        new StatsController(interactor).viewStats();

        assertEquals(1, calls[0]);
    }
}
