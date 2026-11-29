package ballondor;

/**
 * Which seasons are used for what. The model only ever learns from the past.
 */
public class SeasonSplit {

    public static final int[] TRAINING = {2018, 2019, 2021, 2022, 2023};

    // Used to tune the model while developing.
    public static final int VALIDATION = 2024;

    // Not looked at until the final report, so the reported accuracy is honest.
    public static final int[] FINAL_TEST = {2025, 2026};

    public static final int[] ALL = {2018, 2019, 2021, 2022, 2023, 2024, 2025, 2026};
}