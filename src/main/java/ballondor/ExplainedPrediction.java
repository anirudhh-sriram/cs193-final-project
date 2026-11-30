package ballondor;

import java.util.ArrayList;

/**
 * A predicted nominee together with the factors that make up their score.
 */
public record ExplainedPrediction(Prediction prediction, ArrayList<Factor> factors) {}