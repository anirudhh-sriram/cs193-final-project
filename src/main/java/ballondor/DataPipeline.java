package ballondor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Runs the data steps in order (load, join, build features) so the program and the tests share one copy.
 */
public class DataPipeline {

    // 900 minutes is about ten full matches, enough to remove players who barely played.
    public static final int MIN_MINUTES = 900;

    private static final Path DATA_FOLDER = Path.of("data");

    public static ArrayList<FeatureRow> loadFeatureRows() throws IOException {
        ArrayList<StatsEntry> stats = StatsLoader.loadSeasons(DATA_FOLDER.resolve("raw"), SeasonSplit.ALL);
        ArrayList<LabelEntry> labels = LabelLoader.load(DATA_FOLDER.resolve("ballon_dor_labels.csv"));
        ArrayList<TrophyEntry> trophies = TrophyLoader.load(DATA_FOLDER.resolve("trophies.csv"));

        JoinResult joined = SeasonJoiner.join(stats, labels);
        return FeatureBuilder.build(joined.rows(), trophies, MIN_MINUTES);
    }
}