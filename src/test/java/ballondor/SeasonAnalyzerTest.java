package ballondor;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeasonAnalyzerTest {

    private static ArrayList<FeatureRow> rows;

    @BeforeAll
    static void loadRows() throws IOException {
        rows = DataPipeline.loadFeatureRows();
    }

    @Test
    void returnsThirtyExplainedNominees() {
        SeasonResult result = SeasonAnalyzer.analyze(rows, 2024);

        assertEquals(30, result.nominees().size());
        assertEquals(2024, result.season());
    }

    @Test
    void everyNomineesFactorsSumToTheirScore() {
        SeasonResult result = SeasonAnalyzer.analyze(rows, 2024);

        for (ExplainedPrediction nominee : result.nominees()) {
            double sum = 0;
            for (Factor factor : nominee.factors()) {
                sum += factor.contribution();
            }
            assertEquals(nominee.prediction().score(), sum, 1e-9);
        }
    }

    @Test
    void seasonWithoutAnAwardIsRejected() {
        // () -> ... is a lambda here: it just wraps the code so assertThrows can run it and watch for the exception.
        assertThrows(IllegalArgumentException.class, () -> SeasonAnalyzer.analyze(rows, 2020));
    }

    @Test
    void winnerRankIsEitherNotInDataOrAValidPosition() {
        SeasonScore score = SeasonAnalyzer.analyze(rows, 2024).score();

        assertTrue(score.winnerRank() == SeasonScore.WINNER_NOT_IN_DATA || score.winnerRank() >= 1);
    }
}