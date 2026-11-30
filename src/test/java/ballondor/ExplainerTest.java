package ballondor;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplainerTest {

    private static ArrayList<FeatureRow> rows;

    @BeforeAll
    static void loadRows() throws IOException {
        rows = DataPipeline.loadFeatureRows();
    }

    @Test
    void factorsAddUpToTheModelScore() {
        VoteShareModel model = VoteShareModel.train(rows, SeasonSplit.TRAINING);
        // subList takes the first 20 rows; wrapping it in a new ArrayList makes a separate copy.
        ArrayList<FeatureRow> sample = new ArrayList<>(FeatureRow.ofSeason(rows, SeasonSplit.VALIDATION).subList(0, 20));
        double[] scores = model.score(sample);

        for (int i = 0; i < sample.size(); i++) {
            double sum = 0;
            for (Factor factor : Explainer.explain(model, sample.get(i))) {
                sum += factor.contribution();
            }
            assertEquals(scores[i], sum, 1e-9, "Factors do not add up for row " + i);
        }
    }
}