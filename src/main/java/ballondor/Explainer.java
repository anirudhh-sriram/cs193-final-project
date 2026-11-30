package ballondor;

import java.util.ArrayList;

/**
 * Explains a score by splitting it into different factors. These factors add up exactly to the
 * model's score, so nothing is hidden in the explanation.
 */
public class Explainer {

    public static final String BASELINE_NAME = "Baseline (average player)";

    private record FactorGroup(String name, String[] featureNames) {}

    // Each trophy has two features in the model, which is a yes/no flag and a goal contributions flag.
    // The model multiplies the winning trophy with the player's goal contribution to the trophy,
    // but the reader only needs to know final score, which is why they are grouped together.
    private static final FactorGroup[] GROUPS = {
            new FactorGroup("Goals and assists", new String[] {"goals", "assists"}),
            new FactorGroup("Playing time", new String[] {"minutes"}),
            new FactorGroup("Position", new String[] {"is_forward", "is_midfielder", "is_defender"}),
            new FactorGroup("Club won the league",
                    new String[] {"club_won_league", "contributions_at_league_winner"}),
            new FactorGroup("Club won the Champions League",
                    new String[] {"club_won_champions_league", "contributions_at_champions_league_winner"}),
            new FactorGroup("Nation won a tournament",
                    new String[] {"nation_won_tournament", "contributions_for_tournament_winner"})
    };

    public static ArrayList<Factor> explain(VoteShareModel model, FeatureRow row) {
        ArrayList<Factor> factors = new ArrayList<>();
        factors.add(new Factor(BASELINE_NAME, model.intercept()));

        for (FactorGroup group : GROUPS) {
            double contribution = 0;
            for (String featureName : group.featureNames()) {
                int featureIndex = FeatureBuilder.indexOf(featureName);
                contribution += model.weightOf(featureName) * row.features()[featureIndex];
            }
            factors.add(new Factor(group.name(), contribution));
        }
        return factors;
    }
}