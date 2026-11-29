package ballondor;

/**
 * One player's totals for one season, with players who changed clubs mid-season
 * already combined into a single entry.
 */
public record StatsEntry(
        int seasonEndYear,
        String playerId,
        String player,
        String nation,
        String position,
        String squad,
        String league,
        int age,
        int matchesPlayed,
        int starts,
        int minutes,
        int goals,
        int assists,
        int nonPenaltyGoals) {

    /**
     * Combines two rows for the same player and season, one per club. Counting stats are added up.
     * Position, club, league, and age come from the row with more minutes, so the "main" club
     * is the one where the player spent the most time.
     */
    public StatsEntry mergedWith(StatsEntry other) {
        StatsEntry main = this;
        if (other.minutes() > minutes()) {
            main = other;
        }
        return new StatsEntry(seasonEndYear, playerId, main.player(), main.nation(), main.position(),
                main.squad(), main.league(), main.age(),
                matchesPlayed + other.matchesPlayed(), starts + other.starts(),
                minutes + other.minutes(), goals + other.goals(), assists + other.assists(),
                nonPenaltyGoals + other.nonPenaltyGoals());
    }
}