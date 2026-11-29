package ballondor;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeasonJoinerTest {

    private static final int[] SEASONS = {2018, 2019, 2021, 2022, 2023, 2024, 2025, 2026};

    // Nominees ("year|name") who played outside the Big 5 that season, so the Big 5 files cannot contain them.
// The labels list the club a player joined that summer, so 2019's Barcelona/Juventus/Atlético
// players were still at Ajax or Benfica during the 2018/19 season.
    private static final String[] OUTSIDE_BIG_5 = {
            "2019|Dušan Tadić", "2019|Donny van de Beek", "2019|Frenkie de Jong",
            "2019|Matthijs de Ligt", "2019|João Félix", "2022|Sébastien Haller",
            "2022|Darwin Núñez", "2025|Viktor Gyökeres", "2026|Lionel Messi",
            "2026|Sadio Mané", "2026|Julián Quiñones"
    };

    @Test
    void everyNomineeIsMatchedUnlessOutsideBig5() throws IOException {
        JoinResult result = joinAllSeasons();

        ArrayList<String> unexpected = new ArrayList<>();
        for (LabelEntry label : result.unmatchedLabels()) {
            String key = label.awardYear() + "|" + label.player();
            if (!isOutsideBig5(key)) {
                unexpected.add(key);
            }
        }
        assertTrue(unexpected.isEmpty(), "Unmatched nominees (fix spelling or add an alias): " + unexpected);
    }

    @Test
    void everyMatchedNomineeAppearsExactlyOnce() throws IOException {
        ArrayList<LabelEntry> labels = LabelLoader.load(Path.of("data", "ballon_dor_labels.csv"));
        JoinResult result = joinAllSeasons();

        int nominees = 0;
        for (PlayerSeason row : result.rows()) {
            if (row.isNominee()) {
                nominees++;
            }
        }
        // If two labels ever claimed the same stats row, one would be lost and this would be off by one.
        assertEquals(labels.size(), nominees + result.unmatchedLabels().size());
    }

    @Test
    void winnerOfLatestAwardKeepsRankAndPoints() throws IOException {
        JoinResult result = joinAllSeasons();

        for (PlayerSeason row : result.rows()) {
            if (row.stats().seasonEndYear() == 2026 && row.rank() == 1) {
                assertEquals("harry kane", NameNormalizer.normalize(row.stats().player()));
                assertEquals(1055, row.points());
                return;
            }
        }
        throw new AssertionError("No 2026 winner found in the joined data");
    }

    private static JoinResult joinAllSeasons() throws IOException {
        ArrayList<StatsEntry> stats = StatsLoader.loadSeasons(Path.of("data", "raw"), SEASONS);
        ArrayList<LabelEntry> labels = LabelLoader.load(Path.of("data", "ballon_dor_labels.csv"));
        return SeasonJoiner.join(stats, labels);
    }

    private static boolean isOutsideBig5(String key) {
        for (String known : OUTSIDE_BIG_5) {
            if (known.equals(key)) {
                return true;
            }
        }
        return false;
    }
}