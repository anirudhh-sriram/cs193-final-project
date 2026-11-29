package ballondor;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BacktesterTest {

    @Test
    void scoresAreConsistentWithTheirCeilings() throws IOException {
        ArrayList<FeatureRow> rows = DataPipeline.loadFeatureRows();

        Backtester.Result result = Backtester.walkForward(rows, SeasonSplit.WALK_FORWARD_VALIDATION);

        assertEquals(SeasonSplit.WALK_FORWARD_VALIDATION.length, result.model().size());
        assertEquals(SeasonSplit.WALK_FORWARD_VALIDATION.length, result.baseline().size());
        for (SeasonScore score : result.model()) {
            assertTrue(score.nomineesFound() <= score.nomineesInData());
            assertTrue(score.nomineesFound() <= SeasonPredictor.NOMINEE_COUNT);
            assertTrue(score.top5Found() <= score.top5InData());
        }
    }
}