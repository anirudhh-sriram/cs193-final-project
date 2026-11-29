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
     * If a player has 2 clubs, it adds up their stats for those two clubs, so that the player
     * does not have two different stats in the same season. Their 'main' club will be counted
     * as the one they played more minutes that season.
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