package ballondor;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrophyLoaderTest {

    private static final Path TROPHIES = Path.of("data", "trophies.csv");
    private static final int[] SEASONS = {2018, 2019, 2021, 2022, 2023, 2024, 2025, 2026};

    @Test
    void everySeasonHasFiveLeagueTitlesAndOneChampionsLeague() throws IOException {
        ArrayList<TrophyEntry> trophies = TrophyLoader.load(TROPHIES);

        for (int season : SEASONS) {
            int leagueTitles = 0;
            int championsLeagues = 0;
            for (TrophyEntry trophy : trophies) {
                if (trophy.seasonEndYear() == season) {
                    if (trophy.isLeagueTitle()) {
                        leagueTitles++;
                    }
                    if (trophy.isChampionsLeague()) {
                        championsLeagues++;
                    }
                }
            }
            assertEquals(5, leagueTitles, "Wrong number of league titles in " + season);
            assertEquals(1, championsLeagues, "Wrong number of Champions League winners in " + season);
        }
    }
}