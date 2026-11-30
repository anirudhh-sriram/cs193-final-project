package ballondor;

/**
 * One player's stats for one season, with their Ballon d'Or result attached.
 * Players outside the top 30 have rank NOT_NOMINATED and zero points.
 */
public record PlayerSeason(StatsEntry stats, int rank, int points) {

    public static final int NOT_NOMINATED = 0;

    public boolean isNominee() {
        return rank != NOT_NOMINATED;
    }
    public String rankLabel() {
        if (isNominee()) {
            return String.valueOf(rank);
        }
        return "-";
    }
}