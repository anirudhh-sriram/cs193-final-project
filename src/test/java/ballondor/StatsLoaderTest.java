package ballondor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class StatsLoaderTest {

    private static final Path SEASON_2026 = Path.of("data", "raw", "fbref_2026.csv");

    @Test
    void playerWhoChangedClubsGetsOneCombinedEntry() throws IOException {
        ArrayList<StatsEntry> season = StatsLoader.loadSeason(SEASON_2026, 2026);

        StatsEntry abdelli = findByPlayerId(season, "7978cbf0");

        // The raw file has two rows for him: Marseille (138 min) and Angers (943 min, 2 goals).
        assertEquals(1081, abdelli.minutes());
        assertEquals(2, abdelli.goals());
        assertEquals("Angers", abdelli.squad());
    }

    @Test
    void messyFieldsAreCleaned() throws IOException {
        ArrayList<StatsEntry> season = StatsLoader.loadSeason(SEASON_2026, 2026);

        StatsEntry aaronson = findByPlayerId(season, "5bc43860");

        assertEquals("USA", aaronson.nation());
        assertEquals("MF", aaronson.position());
        assertEquals("Premier League", aaronson.league());
        assertEquals(24, aaronson.age());
        assertEquals(4, aaronson.goals());
        assertEquals(5, aaronson.assists());
    }

    @Test
    void noPlayerAppearsTwiceInOneSeason() throws IOException {
        ArrayList<StatsEntry> season = StatsLoader.loadSeason(SEASON_2026, 2026);

        for (int i = 0; i < season.size(); i++) {
            for (int j = i + 1; j < season.size(); j++) {
                assertNotEquals(season.get(i).playerId(), season.get(j).playerId(),
                        "Not merged: " + season.get(i).player());
            }
        }
    }
    @Test
    void blankAgeAndNationAreKeptAsUnknown() throws IOException {
        ArrayList<StatsEntry> season = StatsLoader.loadSeason(SEASON_2026, 2026);

        StatsEntry orejuela = findByPlayerId(season, "18e70be1");

        assertEquals(StatsLoader.UNKNOWN_AGE, orejuela.age());
        assertEquals("", orejuela.nation());
        assertEquals(90, orejuela.minutes());
    }

    @Test
    void allSeasonsLoad() throws IOException {
        int[] seasons = {2018, 2019, 2021, 2022, 2023, 2024, 2025, 2026};

        ArrayList<StatsEntry> all = StatsLoader.loadSeasons(Path.of("data", "raw"), seasons);

        // A Big 5 season has roughly 2,000+ players; far fewer means a file was cut off.
        assertTrue(all.size() > 8 * 2500, "Suspiciously few rows: " + all.size());
    }
    private static StatsEntry findByPlayerId(ArrayList<StatsEntry> season, String playerId) {
        for (StatsEntry entry : season) {
            if (entry.playerId().equals(playerId)) {
                return entry;
            }
        }
        assertNotNull(null, "No entry for player id " + playerId);
        return null;
    }
}