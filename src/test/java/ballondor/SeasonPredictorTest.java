package ballondor;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeasonPredictorTest {

    private static ArrayList<Prediction> predictions;

    @BeforeAll
    static void predictValidationSeason() throws IOException {
        ArrayList<FeatureRow> rows = DataPipeline.loadFeatureRows();
        VoteShareModel model = VoteShareModel.train(rows, SeasonSplit.TRAINING);
        predictions = SeasonPredictor.predictNominees(model, rows, SeasonSplit.VALIDATION);
    }

    @Test
    void returnsExactlyThirtyNominees() {
        assertEquals(SeasonPredictor.NOMINEE_COUNT, predictions.size());
    }

    @Test
    void probabilitiesSumToOne() {
        double sum = 0;
        for (Prediction prediction : predictions) {
            sum += prediction.winProbability();
        }
        assertEquals(1.0, sum, 1e-9);
    }

    @Test
    void ranksRunFromOneAndScoresNeverIncrease() {
        for (int i = 0; i < predictions.size(); i++) {
            assertEquals(i + 1, predictions.get(i).predictedRank());
            if (i > 0) {
                assertTrue(predictions.get(i).score() <= predictions.get(i - 1).score());
            }
        }
    }
}