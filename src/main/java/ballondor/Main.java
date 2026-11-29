package ballondor;

import java.io.IOException;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) throws IOException {
        ArrayList<FeatureRow> rows = DataPipeline.loadFeatureRows();
        Backtester.Result result = Backtester.walkForward(rows, SeasonSplit.FINAL_TEST);
        System.out.println(BacktestReport.format(result));
    }
}