package ballondor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeasonSplitTest {

    @Test
    void beforeReturnsOnlyEarlierSeasons() {
        assertArrayEquals(new int[] {2018, 2019}, SeasonSplit.before(2021));
    }

    @Test
    void allExceptLeavesOutTheGivenSeason() {
        assertArrayEquals(new int[] {2018, 2019, 2021, 2022, 2023, 2025, 2026}, SeasonSplit.allExcept(2024));
    }

    @Test
    void seasonWithoutAnAwardIsNotLabeled() {
        assertFalse(SeasonSplit.isLabeled(2020));
        assertTrue(SeasonSplit.isLabeled(2024));
    }
}