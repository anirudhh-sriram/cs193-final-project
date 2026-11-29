package ballondor;

/**
 * A team title won in one season: a club's league title or Champions League,
 * or an international tournament.
 */
public record TrophyEntry(int seasonEndYear, String trophy, String winner) {

    private static final String[] LEAGUES = {"Premier League", "La Liga", "Bundesliga", "Serie A", "Ligue 1"};
    private static final String CHAMPIONS_LEAGUE = "UEFA Champions League";
    private static final String[] TOURNAMENTS = {"FIFA World Cup", "UEFA Euro", "Copa América"};

    public boolean isLeagueTitle() {
        return contains(LEAGUES, trophy);
    }

    public boolean isChampionsLeague() {
        return trophy.equals(CHAMPIONS_LEAGUE);
    }

    public boolean isTournament() {
        return contains(TOURNAMENTS, trophy);
    }

    public boolean isKnownTrophy() {
        return isLeagueTitle() || isChampionsLeague() || isTournament();
    }

    private static boolean contains(String[] options, String value) {
        for (String option : options) {
            if (option.equals(value)) {
                return true;
            }
        }
        return false;
    }
}