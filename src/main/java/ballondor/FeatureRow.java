package ballondor;

import java.util.ArrayList;

/**
 * One player-season as numbers the model can use. The values follow the order of
 * FeatureBuilder.FEATURE_NAMES.
 */
public record FeatureRow(PlayerSeason player, double[] features) {
    public int season() {
        return player.stats().seasonEndYear();
    }

    public static ArrayList<FeatureRow> ofSeason(ArrayList<FeatureRow> rows, int season) {
        ArrayList<FeatureRow> matches = new ArrayList<>();
        for (FeatureRow row : rows) {
            if (row.season() == season) {
                matches.add(row);
            }
        }
        return matches;
    }
}