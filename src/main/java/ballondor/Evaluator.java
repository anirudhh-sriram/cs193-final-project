package ballondor;

import java.util.ArrayList;

/**
 * Compares a ranking of one season's players with what actually happened.
 */
public class Evaluator {

    private static final int TOP_FIVE = 5;

    // ranked must be every player of the season, best first.
    public static SeasonScore evaluate(ArrayList<FeatureRow> ranked, int season) {
        int nomineesInData = 0;
        int top5InData = 0;
        int winnerRank = SeasonScore.WINNER_NOT_IN_DATA;

        for (int i = 0; i < ranked.size(); i++) {
            PlayerSeason player = ranked.get(i).player();
            if (player.isNominee()) {
                nomineesInData++;
            }
            if (isInRealTopFive(player)) {
                top5InData++;
            }
            if (player.rank() == 1) {
                winnerRank = i + 1;
            }
        }

        int nomineesFound = 0;
        for (int i = 0; i < Math.min(SeasonPredictor.NOMINEE_COUNT, ranked.size()); i++) {
            if (ranked.get(i).player().isNominee()) {
                nomineesFound++;
            }
        }

        int top5Found = 0;
        for (int i = 0; i < Math.min(TOP_FIVE, ranked.size()); i++) {
            if (isInRealTopFive(ranked.get(i).player())) {
                top5Found++;
            }
        }
        return new SeasonScore(season, nomineesFound, nomineesInData, winnerRank, top5Found, top5InData);
    }

    private static boolean isInRealTopFive(PlayerSeason player) {
        return player.rank() >= 1 && player.rank() <= TOP_FIVE;
    }
}