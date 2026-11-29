package ballondor;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeatureBuilderTest {

    private static final Path TROPHIES = Path.of("data", "trophies.csv");
    private static final int[] SEASONS = {2018, 2019, 2021, 2022, 2023, 2024, 2025, 2026};
    private static final int MIN_MINUTES = 900;

    @Test
    void everyTrophyWinnerMatchesANameInTheStats() throws IOException {
        ArrayList<StatsEntry> stats = StatsLoader.loadSeasons(Path.of("data", "raw"), SEASONS);
        ArrayList<TrophyEntry> trophies = TrophyLoader.load(TROPHIES);

        ArrayList<String> unmatched = new ArrayList<>();
        for (TrophyEntry trophy : trophies) {
            if (!anyStatsRowMatches(stats, trophy)) {
                unmatched.add(trophy.seasonEndYear() + "|" + trophy.winner());
            }
        }
        assertTrue(unmatched.isEmpty(),
                "Winners not found in the stats (fix the spelling in trophies.csv): " + unmatched);
    }

    @Test
    void famousSeasonsGetTheRightTrophyFlags() throws IOException {
        ArrayList<FeatureRow> rows = buildAllRows();

        // Messi's 2022/23 season: PSG won Ligue 1, lost in the Champions League, Argentina won the World Cup.
        FeatureRow messi = find(rows, 2023, "Lionel Messi");
        assertEquals(1.0, valueOf(messi, "club_won_league"));
        assertEquals(0.0, valueOf(messi, "club_won_champions_league"));
        assertEquals(1.0, valueOf(messi, "nation_won_tournament"));

        // Dembélé's 2025/26 season: PSG won both, France did not win the World Cup.
        FeatureRow dembele = find(rows, 2026, "Ousmane Dembélé");
        assertEquals(1.0, valueOf(dembele, "club_won_league"));
        assertEquals(1.0, valueOf(dembele, "club_won_champions_league"));
        assertEquals(0.0, valueOf(dembele, "nation_won_tournament"));

        // Kane's 2025/26 season: Bayern won the league but not the Champions League; England did not win.
        FeatureRow kane = find(rows, 2026, "Harry Kane");
        assertEquals(1.0, valueOf(kane, "club_won_league"));
        assertEquals(0.0, valueOf(kane, "club_won_champions_league"));
        assertEquals(0.0, valueOf(kane, "nation_won_tournament"));
    }

    @Test
    void everyRowHasOneValuePerFeatureName() throws IOException {
        for (FeatureRow row : buildAllRows()) {
            assertEquals(FeatureBuilder.FEATURE_NAMES.length, row.features().length);
        }
    }

    @Test
    void minutesCutoffKeepsAlmostAllNominees() throws IOException {
        ArrayList<StatsEntry> stats = StatsLoader.loadSeasons(Path.of("data", "raw"), SEASONS);
        ArrayList<LabelEntry> labels = LabelLoader.load(Path.of("data", "ballon_dor_labels.csv"));
        JoinResult joined = SeasonJoiner.join(stats, labels);
        ArrayList<FeatureRow> kept = FeatureBuilder.build(joined.rows(), TrophyLoader.load(TROPHIES), MIN_MINUTES);

        int nomineesBefore = countNominees(joined.rows());
        int nomineesAfter = 0;
        for (FeatureRow row : kept) {
            if (row.player().isNominee()) {
                nomineesAfter++;
            }
        }
        // 95% is a judgement call: losing a few injured stars is acceptable, losing many means the cutoff is too high.
        assertTrue(nomineesAfter >= 0.95 * nomineesBefore,
                "Cutoff removed too many nominees: kept " + nomineesAfter + " of " + nomineesBefore);
    }

    @Test
    void interactionFeaturesAreNonZeroOnlyWhenTheTrophyWasWon() throws IOException {
        ArrayList<FeatureRow> rows = buildAllRows();

        FeatureRow dembele = find(rows, 2026, "Ousmane Dembélé");
        double contributions = valueOf(dembele, "goals") + valueOf(dembele, "assists");
        assertEquals(contributions, valueOf(dembele, "contributions_at_champions_league_winner"));

        // England did not win the 2026 World Cup, so Kane's tournament interaction must be zero.
        FeatureRow kane = find(rows, 2026, "Harry Kane");
        assertEquals(0.0, valueOf(kane, "contributions_for_tournament_winner"));
    }
    private static ArrayList<FeatureRow> buildAllRows() throws IOException {
        ArrayList<StatsEntry> stats = StatsLoader.loadSeasons(Path.of("data", "raw"), SEASONS);
        ArrayList<LabelEntry> labels = LabelLoader.load(Path.of("data", "ballon_dor_labels.csv"));
        JoinResult joined = SeasonJoiner.join(stats, labels);
        return FeatureBuilder.build(joined.rows(), TrophyLoader.load(TROPHIES), MIN_MINUTES);
    }

    private static int countNominees(ArrayList<PlayerSeason> rows) {
        int count = 0;
        for (PlayerSeason row : rows) {
            if (row.isNominee()) {
                count++;
            }
        }
        return count;
    }

    // Tournaments are won by nations, so those rows are compared against the nation column instead of the club.
    private static boolean anyStatsRowMatches(ArrayList<StatsEntry> stats, TrophyEntry trophy) {
        for (StatsEntry entry : stats) {
            if (entry.seasonEndYear() == trophy.seasonEndYear()) {
                String name = entry.squad();
                if (trophy.isTournament()) {
                    name = entry.nation();
                }
                if (name.equals(trophy.winner())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static FeatureRow find(ArrayList<FeatureRow> rows, int season, String playerName) {
        String target = NameNormalizer.normalize(playerName);
        for (FeatureRow row : rows) {
            StatsEntry stats = row.player().stats();
            if (stats.seasonEndYear() == season && NameNormalizer.normalize(stats.player()).equals(target)) {
                return row;
            }
        }
        throw new AssertionError("No row for " + playerName + " in " + season
                + " (below the minutes cutoff, or not in the stats?)");
    }

    private static double valueOf(FeatureRow row, String featureName) {
        return row.features()[FeatureBuilder.indexOf(featureName)];
    }
}