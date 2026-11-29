package ballondor;

/**
 * How well one ranking did in one season. "InData" values are the ceiling: real nominees who are
 * actually in the data, since players outside the Big 5 or under the minutes cutoff cannot be found.
 */
public record SeasonScore(int season, int nomineesFound, int nomineesInData,
                          int winnerRank, int top5Found, int top5InData) {

    public static final int WINNER_NOT_IN_DATA = 0;
}