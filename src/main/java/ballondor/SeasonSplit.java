package ballondor;

import java.util.ArrayList;

/**
 * Which seasons are used for what. The model only ever learns from the past.
 */
public class SeasonSplit {

    public static final int[] TRAINING = {2018, 2019, 2021, 2022, 2023};

    // Used to tune the model while developing.
    public static final int VALIDATION = 2024;

    // Not looked at until the final report, so the reported accuracy is honest.
    public static final int[] FINAL_TEST = {2025, 2026};
    // Since 2024 is the only validation season, one lucky or unlucky season can decide everything.
    //so the model can now also predict 4 seasons, from 2021 through 2024 to make it more accurate.
    public static final int[] WALK_FORWARD_VALIDATION = {2021, 2022, 2023, 2024};

    public static final int[] ALL = {2018, 2019, 2021, 2022, 2023, 2024, 2025, 2026};

    public static boolean isLabeled(int season) {
        for (int candidate : ALL) {
            if (candidate == season) {
                return true;
            }
        }
        return false;
    }

    public static int[] before(int season) {
        ArrayList<Integer> kept = new ArrayList<>();
        for (int candidate : ALL) {
            if (candidate < season) {
                kept.add(candidate);
            }
        }
        return toArray(kept);
    }

    public static int[] allExcept(int season) {
        ArrayList<Integer> kept = new ArrayList<>();
        for (int candidate : ALL) {
            if (candidate != season) {
                kept.add(candidate);
            }
        }
        return toArray(kept);
    }

    private static int[] toArray(ArrayList<Integer> values) {
        int[] array = new int[values.size()];
        for (int i = 0; i < values.size(); i++) {
            array[i] = values.get(i);
        }
        return array;
    }
}