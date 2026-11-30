package ballondor;

import java.util.ArrayList;

/**
 * Everything known about one season's prediction: the predicted top 30 with explanations,
 * and how that ranking compares with what actually happened.
 */
public record SeasonResult(int season, ArrayList<ExplainedPrediction> nominees, SeasonScore score) {}