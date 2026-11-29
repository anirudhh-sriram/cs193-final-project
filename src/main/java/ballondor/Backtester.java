package ballondor;

import java.util.ArrayList;

/**
 * Each test season is predicted by a model trained only on earlier seasons, so the model
 * never learns from the future.
 */
public class Backtester {

    public record Result(ArrayList<SeasonScore> model, ArrayList<SeasonScore> baseline) {}

    public static Result walkForward(ArrayList<FeatureRow> rows, int[] testSeasons) {
        ArrayList<SeasonScore> modelScores = new ArrayList<>();
        ArrayList<SeasonScore> baselineScores = new ArrayList<>();

        for (int season : testSeasons) {
            VoteShareModel trained = VoteShareModel.train(rows, seasonsBefore(season));
            modelScores.add(Evaluator.evaluate(SeasonPredictor.rankAllPlayers(trained, rows, season), season));
            baselineScores.add(Evaluator.evaluate(BaselineRanker.rankAllPlayers(rows, season), season));
        }
        return new Result(modelScores, baselineScores);
    }

    private static int[] seasonsBefore(int season) {
        int count = 0;
        for (int candidate : SeasonSplit.ALL) {
            if (candidate < season) {
                count++;
            }
        }

        int[] earlier = new int[count];
        int next = 0;
        for (int candidate : SeasonSplit.ALL) {
            if (candidate < season) {
                earlier[next] = candidate;
                next++;
            }
        }
        return earlier;
    }
}