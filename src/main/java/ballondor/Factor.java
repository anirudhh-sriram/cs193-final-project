package ballondor;

/**
 * One readable piece of a score, in vote-share units (0.01 = one percentage point of the vote).
 */
public record Factor(String name, double contribution) {}