package ballondor;

import java.util.ArrayList;

/**
 * Scores every player in a season. Either returns the full ranking (for evaluation)
 * or keeps the top 30 as the predicted nominees with win probabilities.
 */
public class SeasonPredictor {

    public static final int NOMINEE_COUNT = 30;

    private record ScoredRow(FeatureRow row, double score) {}

    public static ArrayList<FeatureRow> rankAllPlayers(VoteShareModel model, ArrayList<FeatureRow> allRows, int season) {
        ArrayList<FeatureRow> ranked = new ArrayList<>();
        for (ScoredRow scored : scoreSeason(model, allRows, season)) {
            ranked.add(scored.row());
        }
        return ranked;
    }

    public static ArrayList<Prediction> predictNominees(VoteShareModel model, ArrayList<FeatureRow> allRows, int season) {
        ArrayList<ScoredRow> scored = scoreSeason(model, allRows, season);

        // A linear model can output negative values, which make no sense as vote shares, so they count as 0.
        // Probabilities are normalized over the top 30 only: the real vote share is a share among the 30
        // listed nominees, and spreading it over ~1,500 players would give every contender a tiny number.
        double total = 0;
        for (int i = 0; i < NOMINEE_COUNT; i++) {
            total += Math.max(scored.get(i).score(), 0);
        }

        ArrayList<Prediction> predictions = new ArrayList<>();
        for (int i = 0; i < NOMINEE_COUNT; i++) {
            double clipped = Math.max(scored.get(i).score(), 0);
            double probability = 1.0 / NOMINEE_COUNT;
            if (total > 0) {
                probability = clipped / total;
            }
            predictions.add(new Prediction(scored.get(i).row(), scored.get(i).score(), i + 1, probability));
        }
        return predictions;
    }

    private static ArrayList<ScoredRow> scoreSeason(VoteShareModel model, ArrayList<FeatureRow> allRows, int season) {
        ArrayList<FeatureRow> seasonRows = FeatureRow.ofSeason(allRows, season);
        if (seasonRows.size() < NOMINEE_COUNT) {
            throw new IllegalArgumentException("Too few players in season " + season + ": " + seasonRows.size());
        }

        double[] scores = model.score(seasonRows);
        ArrayList<ScoredRow> scored = new ArrayList<>();
        for (int i = 0; i < seasonRows.size(); i++) {
            scored.add(new ScoredRow(seasonRows.get(i), scores[i]));
        }
        // Highest score first. (a, b) -> ... is a small inline function telling sort() how to compare two rows.
        scored.sort((a, b) -> Double.compare(b.score(), a.score()));
        return scored;
    }
}