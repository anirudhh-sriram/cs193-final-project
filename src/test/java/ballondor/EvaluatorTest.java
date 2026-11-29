package ballondor;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EvaluatorTest {

    // A made-up player with the given real Ballon d'Or rank (0 = not nominated).
    private static FeatureRow player(String name, int rank) {
        StatsEntry stats = new StatsEntry(2024, name, name, "ENG", "FW", "Club", "League",
                25, 30, 30, 2500, 10, 5, 10);
        return new FeatureRow(new PlayerSeason(stats, rank, 0), new double[FeatureBuilder.FEATURE_NAMES.length]);
    }

    private static ArrayList<FeatureRow> rankingWith(int[] realRanksByPosition) {
        ArrayList<FeatureRow> ranked = new ArrayList<>();
        for (int i = 0; i < realRanksByPosition.length; i++) {
            ranked.add(player("p" + i, realRanksByPosition[i]));
        }
        return ranked;
    }

    @Test
    void countsNomineesWinnerAndTopFiveCorrectly() {
        int[] ranks = new int[40];
        ranks[3] = 1;   // the real winner, ranked 4th by the model
        ranks[0] = 2;
        ranks[10] = 3;
        ranks[35] = 4;  // a real nominee the model ranked outside its top 30
        ranks[1] = 5;

        SeasonScore score = Evaluator.evaluate(rankingWith(ranks), 2024);

        assertEquals(4, score.nomineesFound());   // positions 3, 0, 10, 1 are inside the top 30
        assertEquals(5, score.nomineesInData());
        assertEquals(4, score.winnerRank());
        assertEquals(3, score.top5Found());       // among the model's first five: ranks 2, 5, and 1
        assertEquals(5, score.top5InData());
    }

    @Test
    void winnerMissingFromDataIsReportedAsNotInData() {
        int[] ranks = new int[40];
        ranks[2] = 2;

        SeasonScore score = Evaluator.evaluate(rankingWith(ranks), 2024);

        assertEquals(SeasonScore.WINNER_NOT_IN_DATA, score.winnerRank());
    }
}