package ballondor;

import java.util.ArrayList;

/**
 * Turns backtest results into a readable table, and applies the rule for "the model beats the baseline".
 */
public class BacktestReport {

    private static final String COLUMNS = "nominees  winner  top-5";

    public static String format(Backtester.Result result) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("%-7s %-30s %-30s%n", "Season", "MODEL", "BASELINE (goals + assists)"));
        text.append(String.format("%-7s %-30s %-30s%n", "", COLUMNS, COLUMNS));

        for (int i = 0; i < result.model().size(); i++) {
            SeasonScore model = result.model().get(i);
            SeasonScore baseline = result.baseline().get(i);
            text.append(String.format("%-7d %-30s %-30s%n", model.season(), describe(model), describe(baseline)));
        }

        text.append(String.format("%nAverage nominees found: model %.1f, baseline %.1f%n",
                averageNomineesFound(result.model()), averageNomineesFound(result.baseline())));
        String verdict = "no";
        if (modelBeatsBaseline(result)) {
            verdict = "yes";
        }
        text.append("Model beats baseline: ").append(verdict);
        return text.toString();
    }

    /**
     * The rule was fixed before looking at any results: the model must find more nominees on average
     * AND place the real winner higher in more seasons than it places them lower.
     */
    public static boolean modelBeatsBaseline(Backtester.Result result) {
        int seasonsBetter = 0;
        int seasonsWorse = 0;
        for (int i = 0; i < result.model().size(); i++) {
            int modelRank = result.model().get(i).winnerRank();
            int baselineRank = result.baseline().get(i).winnerRank();
            // A winner outside the data cannot be ranked by either method, so that season is skipped.
            if (modelRank == SeasonScore.WINNER_NOT_IN_DATA || baselineRank == SeasonScore.WINNER_NOT_IN_DATA) {
                continue;
            }
            if (modelRank < baselineRank) {
                seasonsBetter++;
            } else if (modelRank > baselineRank) {
                seasonsWorse++;
            }
        }
        boolean findsMoreNominees = averageNomineesFound(result.model()) > averageNomineesFound(result.baseline());
        return findsMoreNominees && seasonsBetter > seasonsWorse;
    }

    private static double averageNomineesFound(ArrayList<SeasonScore> scores) {
        double total = 0;
        for (SeasonScore score : scores) {
            total += score.nomineesFound();
        }
        return total / scores.size();
    }

    private static String describe(SeasonScore score) {
        String winner = "n/a";
        if (score.winnerRank() != SeasonScore.WINNER_NOT_IN_DATA) {
            winner = String.valueOf(score.winnerRank());
        }
        return String.format("%2d/%-2d     %-6s %d/%d",
                score.nomineesFound(), score.nomineesInData(), winner, score.top5Found(), score.top5InData());
    }
}