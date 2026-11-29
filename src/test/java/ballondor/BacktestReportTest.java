package ballondor;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BacktestReportTest {

    private static Backtester.Result resultOf(SeasonScore model, SeasonScore baseline) {
        ArrayList<SeasonScore> modelScores = new ArrayList<>();
        ArrayList<SeasonScore> baselineScores = new ArrayList<>();
        modelScores.add(model);
        baselineScores.add(baseline);
        return new Backtester.Result(modelScores, baselineScores);
    }

    @Test
    void modelWinsWhenItFindsMoreNomineesAndRanksTheWinnerHigher() {
        SeasonScore model = new SeasonScore(2024, 20, 28, 3, 3, 5);
        SeasonScore baseline = new SeasonScore(2024, 15, 28, 12, 1, 5);

        assertTrue(BacktestReport.modelBeatsBaseline(resultOf(model, baseline)));
    }

    @Test
    void modelDoesNotWinWhenTheBaselineRanksTheWinnerHigher() {
        SeasonScore model = new SeasonScore(2024, 20, 28, 12, 3, 5);
        SeasonScore baseline = new SeasonScore(2024, 15, 28, 3, 1, 5);

        assertFalse(BacktestReport.modelBeatsBaseline(resultOf(model, baseline)));
    }
}