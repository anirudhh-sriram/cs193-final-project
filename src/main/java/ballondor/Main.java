package ballondor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException {
        System.out.println("Loading data...");
        ArrayList<FeatureRow> rows = DataPipeline.loadFeatureRows();
        Scanner input = new Scanner(System.in);

        System.out.print(prompt());
        // hasNextLine() automatically ends the loop, which is convenient.
        while (input.hasNextLine()) {
            String answer = input.nextLine().trim();
            if (answer.equalsIgnoreCase("q")) {
                break;
            }
            showSeason(answer, rows);
            System.out.print(prompt());
        }
    }

    private static void showSeason(String answer, ArrayList<FeatureRow> rows) {
        try {
            int season = Integer.parseInt(answer);
            System.out.println();
            System.out.println(ConsoleReport.format(SeasonAnalyzer.analyze(rows, season)));
        } catch (NumberFormatException e) {
            System.out.println("Please enter a year like 2024, or q to quit.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static String prompt() {
        StringBuilder years = new StringBuilder();
        for (int i = 0; i < SeasonSplit.ALL.length; i++) {
            if (i > 0) {
                years.append(", ");
            }
            years.append(SeasonSplit.ALL[i]);
        }
        return "Enter a season's end year (" + years + ") or q to quit: ";
    }
}