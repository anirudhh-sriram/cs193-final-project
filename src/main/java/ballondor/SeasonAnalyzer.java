package ballondor;

import java.util.ArrayList;

/**
 * Produces the full result for one season. Used by every user interface, so the analysis lives in one place.
 */
public class SeasonAnalyzer {

    public static SeasonResult analyze(ArrayList<FeatureRow> rows, int season) {
        if (!SeasonSplit.isLabeled(season)) {
            throw new IllegalArgumentException("No Ballon d'Or labels for season " + season);
        }

        // The model never sees the season it is asked about, so a past season is a real prediction, not a replay.
        VoteShareModel model = VoteShareModel.train(rows, SeasonSplit.allExcept(season));

        ArrayList<ExplainedPrediction> nominees = new ArrayList<>();
        for (Prediction prediction : SeasonPredictor.predictNominees(model, rows, season)) {
            nominees.add(new ExplainedPrediction(prediction, Explainer.explain(model, prediction.row())));
        }

        SeasonScore score = Evaluator.evaluate(SeasonPredictor.rankAllPlayers(model, rows, season), season);
        return new SeasonResult(season, nominees, score);
    }
}