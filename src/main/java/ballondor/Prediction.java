package ballondor;

/**
 * The model's verdict on one player in one season.
 */
public record Prediction(FeatureRow row, double score, int predictedRank, double winProbability) {}