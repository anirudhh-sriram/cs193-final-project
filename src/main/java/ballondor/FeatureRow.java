package ballondor;

/**
 * One player-season as numbers the model can use.
 */
public record FeatureRow(PlayerSeason player, double[] features) {}