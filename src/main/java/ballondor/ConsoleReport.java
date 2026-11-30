package ballondor;

/**
 * Formats a season's result as plain text for the terminal.
 */
public class ConsoleReport {

    private static final int FACTORS_SHOWN_FOR = 5;

    public static String format(SeasonResult result) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("Season %s (award year %d)%n", seasonLabel(result.season()), result.season()));
        text.append(String.format("The model was trained on all the other seasons, so it has never seen this one.%n%n"));

        text.append(String.format("%4s  %-26s %-18s %9s  %s%n", "Rank", "Player", "Club", "Win prob.", "Real rank"));
        for (ExplainedPrediction nominee : result.nominees()) {
            Prediction prediction = nominee.prediction();
            StatsEntry stats = prediction.row().player().stats();
            text.append(String.format("%4d  %-26s %-18s %8.1f%%  %s%n",
                    prediction.predictedRank(), stats.player(), stats.squad(),
                    prediction.winProbability() * 100, realRank(prediction.row().player())));
        }
        text.append(String.format("%n%s%n", summarize(result.score())));

        text.append(String.format("%nWhy the top %d scored as they did (percentage points of vote share):%n", FACTORS_SHOWN_FOR));
        for (int i = 0; i < FACTORS_SHOWN_FOR; i++) {
            ExplainedPrediction nominee = result.nominees().get(i);
            text.append(String.format("%n%d. %s%n", i + 1, nominee.prediction().row().player().stats().player()));
            for (Factor factor : nominee.factors()) {
                text.append(String.format("     %-32s %+6.2f pts%n", factor.name(), factor.contribution() * 100));
            }
        }
        return text.toString();
    }

    // The award year is the year the season ends, so 2024 is shown as the 2023/24 season.
    private static String seasonLabel(int seasonEndYear) {
        return (seasonEndYear - 1) + "/" + String.valueOf(seasonEndYear).substring(2);
    }

    private static String realRank(PlayerSeason player) {
        if (player.isNominee()) {
            return String.valueOf(player.rank());
        }
        return "-";
    }

    private static String summarize(SeasonScore score) {
        String winner = "The real winner was ranked #" + score.winnerRank() + " by the model.";
        if (score.winnerRank() == SeasonScore.WINNER_NOT_IN_DATA) {
            winner = "The real winner is not in the data (outside the Big 5, or under the minutes cutoff).";
        }
        return String.format("%d of the model's top 30 were real nominees (at most %d could be found in the data).%n%s",
                score.nomineesFound(), score.nomineesInData(), winner);
    }
}