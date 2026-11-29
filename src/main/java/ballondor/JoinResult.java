package ballondor;

import java.util.ArrayList;

/**
 * The output of joining stats with labels. Every player-season, plus the nominees
 * who could not be matched to any stats row.
 */
public record JoinResult(ArrayList<PlayerSeason> rows, ArrayList<LabelEntry> unmatchedLabels) {}