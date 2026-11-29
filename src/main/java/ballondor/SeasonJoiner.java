package ballondor;

import java.util.ArrayList;

/**
 * Attaches each Ballon d'Or nominee's rank and points to their stats row.
 */
public class SeasonJoiner {

    // Labels whose spelling differs from FBref even after normalizing.
    // Format: { name as written in the labels CSV, name as written in the FBref files }.
    private static final String[][] NAME_ALIASES = {
            {"Fabián Ruiz", "Fabián Ruiz Peña"}
    };

    public static JoinResult join(ArrayList<StatsEntry> stats, ArrayList<LabelEntry> labels) {
        // matchedStats.get(i) is the stats row chosen for labels.get(i), or null if none matched.
        ArrayList<StatsEntry> matchedStats = new ArrayList<>();
        ArrayList<LabelEntry> unmatchedLabels = new ArrayList<>();

        for (LabelEntry label : labels) {
            StatsEntry match = findStatsFor(label, stats);
            matchedStats.add(match);
            if (match == null) {
                unmatchedLabels.add(label);
            }
        }

        ArrayList<PlayerSeason> rows = new ArrayList<>();
        for (StatsEntry entry : stats) {
            rows.add(attachLabel(entry, labels, matchedStats));
        }
        return new JoinResult(rows, unmatchedLabels);
    }

    private static StatsEntry findStatsFor(LabelEntry label, ArrayList<StatsEntry> stats) {
        String target = NameNormalizer.normalize(applyAlias(label.player()));
        StatsEntry best = null;

        for (StatsEntry entry : stats) {
            // An award year is matched to the season that ends in that year (2025 -> 2024/25).
            // The cheap year check runs first so names are only normalized for one season's rows.
            if (entry.seasonEndYear() == label.awardYear()
                    && NameNormalizer.normalize(entry.player()).equals(target)) {
                // If two different players share a name, the one who played more is the likelier nominee.
                if (best == null || entry.minutes() > best.minutes()) {
                    best = entry;
                }
            }
        }
        return best;
    }

    private static String applyAlias(String labelName) {
        for (String[] alias : NAME_ALIASES) {
            if (alias[0].equals(labelName)) {
                return alias[1];
            }
        }
        return labelName;
    }

    private static PlayerSeason attachLabel(StatsEntry entry, ArrayList<LabelEntry> labels,
                                            ArrayList<StatsEntry> matchedStats) {
        for (int i = 0; i < labels.size(); i++) {
            if (entry.equals(matchedStats.get(i))) {
                return new PlayerSeason(entry, labels.get(i).rank(), labels.get(i).points());
            }
        }
        return new PlayerSeason(entry, PlayerSeason.NOT_NOMINATED, 0);
    }

}