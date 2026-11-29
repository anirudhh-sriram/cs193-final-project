package ballondor;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VoteShareModelTest {

    private static ArrayList<FeatureRow> rows;

    @BeforeAll
    static void loadRows() throws IOException {
        rows = DataPipeline.loadFeatureRows();
    }

    @Test
    void voteSharesInEachSeasonSumToOne() {
        double[] shares = VoteShareModel.voteShares(rows);

        for (int season : SeasonSplit.ALL) {
            double sum = 0;
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).player().stats().seasonEndYear() == season) {
                    sum += shares[i];
                }
            }
            assertEquals(1.0, sum, 1e-9, "Shares do not sum to 1 in " + season);
        }
    }

    @Test
    void nonNomineesHaveZeroShare() {
        double[] shares = VoteShareModel.voteShares(rows);

        for (int i = 0; i < rows.size(); i++) {
            if (!rows.get(i).player().isNominee()) {
                assertEquals(0.0, shares[i]);
            }
        }
    }

    @Test
    void modelLearnsThatGoalsHelp() {
        VoteShareModel model = VoteShareModel.train(rows, SeasonSplit.TRAINING);

        // A basic sanity check: if goals did not help, something is wrong with the data or the features.
        assertTrue(model.weightOf("goals") > 0, "Goals weight was " + model.weightOf("goals"));
    }
}