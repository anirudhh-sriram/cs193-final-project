package ballondor;

import java.util.ArrayList;

/**
 * Everything known about one season's prediction: the predicted top 30 with explanations,
 * and how that ranking compares with what actually happened.
 */
public record SeasonResult(int season, ArrayList<ExplainedPrediction> nominees, SeasonScore score) {
    // The award year is the year the season ends, so 2024 is shown as the 2023/24 season.
    public String seasonLabel() {
        return (season - 1) + "/" + String.valueOf(season).substring(2);
    }
}