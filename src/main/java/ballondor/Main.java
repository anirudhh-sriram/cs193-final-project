package ballondor;

import java.io.IOException;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) throws IOException {
        ArrayList<FeatureRow> rows = DataPipeline.loadFeatureRows();
        VoteShareModel model = VoteShareModel.train(rows, SeasonSplit.TRAINING);
        ArrayList<Prediction> predictions = SeasonPredictor.predictNominees(model, rows, SeasonSplit.VALIDATION);

        for (int i = 0; i < 10; i++) {
            StatsEntry stats = predictions.get(i).row().player().stats();
            System.out.printf("%2d. %-25s %-15s %5.1f%%%n",
                    predictions.get(i).predictedRank(), stats.player(), stats.squad(),
                    predictions.get(i).winProbability() * 100);
        }
        for (String name : FeatureBuilder.FEATURE_NAMES) {
            System.out.printf("%-28s %8.4f%n", name, model.weightOf(name));
        }
    }
}