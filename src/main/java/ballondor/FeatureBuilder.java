package ballondor;

import java.util.ArrayList;

/**
 * Turns joined player-seasons into rows of numeric features, dropping players with too few minutes.
 */
public class FeatureBuilder {
    // A fourth "is_goalkeeper" flag is redundant
    // as it is obvious that a player who is from any other position is not GK.
    public static final String[] FEATURE_NAMES = {
            "goals", "assists", "minutes",
            "is_forward", "is_midfielder", "is_defender",
            "club_won_league", "club_won_champions_league", "nation_won_tournament",
            "contributions_at_league_winner", "contributions_at_champions_league_winner",
            "contributions_for_tournament_winner"
    };

    public static ArrayList<FeatureRow> build(ArrayList<PlayerSeason> players,
                                              ArrayList<TrophyEntry> trophies, int minMinutes) {
        ArrayList<FeatureRow> rows = new ArrayList<>();
        for (PlayerSeason player : players) {
            // The cutoff ignores Ballon d'Or labels on purpose, so the same rule can be applied
            // to a season that has no result yet, which is the one being predicted.
            if (player.stats().minutes() >= minMinutes) {
                rows.add(new FeatureRow(player, featuresFor(player.stats(), trophies)));
            }
        }
        return rows;
    }

    public static int indexOf(String featureName) {
        for (int i = 0; i < FEATURE_NAMES.length; i++) {
            if (FEATURE_NAMES[i].equals(featureName)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Unknown feature: " + featureName);
    }

    private static double[] featuresFor(StatsEntry stats, ArrayList<TrophyEntry> trophies) {
        double clubWonLeague = 0;
        double clubWonChampionsLeague = 0;
        double nationWonTournament = 0;
        //Use 0 and 1 here because Smile model can only take numbers.
        for (TrophyEntry trophy : trophies) {
            if (trophy.seasonEndYear() == stats.seasonEndYear()) {
                if (trophy.isLeagueTitle() && trophy.winner().equals(stats.squad())) {
                    clubWonLeague = 1;
                } else if (trophy.isChampionsLeague() && trophy.winner().equals(stats.squad())) {
                    clubWonChampionsLeague = 1;
                } else if (trophy.isTournament() && trophy.winner().equals(stats.nation())) {
                    nationWonTournament = 1;
                }
            }
        }

        // Trophies only help a player who was also a standout, so goal contributions are multiplied by each flag.
        double contributions = stats.goals() + stats.assists();

        // The order here must match FEATURE_NAMES.
        return new double[] {
                stats.goals(), stats.assists(), stats.minutes(),
                positionFlag(stats, "FW"), positionFlag(stats, "MF"), positionFlag(stats, "DF"),
                clubWonLeague, clubWonChampionsLeague, nationWonTournament,
                contributions * clubWonLeague, contributions * clubWonChampionsLeague,
                contributions * nationWonTournament
        };
    }


    private static double positionFlag(StatsEntry stats, String position) {
        if (stats.position().equals(position)) {
            return 1;
        }
        return 0;
    }
}