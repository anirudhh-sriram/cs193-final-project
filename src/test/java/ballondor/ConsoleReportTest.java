package ballondor;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleReportTest {

    @Test
    void reportShowsTheSeasonLabelAndTheTopPredictedPlayer() throws IOException {
        ArrayList<FeatureRow> rows = DataPipeline.loadFeatureRows();
        SeasonResult result = SeasonAnalyzer.analyze(rows, 2024);

        String report = ConsoleReport.format(result);

        assertTrue(report.contains("2023/24"));
        String topPlayer = result.nominees().get(0).prediction().row().player().stats().player();
        assertTrue(report.contains(topPlayer));
    }
}