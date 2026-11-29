package ballondor;

import java.util.ArrayList;

/**
 * The simple method the model has to beat: rank players by goals plus assists, with no learning.
 */
public class BaselineRanker {

    public static ArrayList<FeatureRow> rankAllPlayers(ArrayList<FeatureRow> allRows, int season) {
        // ofSeason returns a new list, so sorting it does not disturb the caller's data.
        ArrayList<FeatureRow> ranked = FeatureRow.ofSeason(allRows, season);
        int goals = FeatureBuilder.indexOf("goals");
        int assists = FeatureBuilder.indexOf("assists");

        ranked.sort((a, b) -> Double.compare(
                b.features()[goals] + b.features()[assists],
                a.features()[goals] + a.features()[assists]));
        return ranked;
    }
}