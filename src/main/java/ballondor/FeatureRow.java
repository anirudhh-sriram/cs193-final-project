package ballondor;

/**
 * One player-season as numbers the model can use. The values follow the order of
 * FeatureBuilder.FEATURE_NAMES; the original PlayerSeason is kept so results can be traced to a player.
 */
public record FeatureRow(PlayerSeason player, double[] features) {}