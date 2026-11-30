package ballondor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException {
        System.out.println("Loading data...");
        ArrayList<FeatureRow> rows = DataPipeline.loadFeatureRows();

        // The console interface stays the same so the original way of running the program
        // never changes.
        if (args.length > 0 && args[0].equals("--web")) {
            writeWebPage(rows);
        } else {
            runConsole(rows);
        }
    }

    private static void writeWebPage(ArrayList<FeatureRow> rows) throws IOException {
        ArrayList<SeasonResult> results = new ArrayList<>();
        for (int season : SeasonSplit.ALL) {
            results.add(SeasonAnalyzer.analyze(rows, season));
        }

        Path page = Path.of("site", "index.html");
        Files.createDirectories(page.getParent());
        Files.writeString(page, HtmlReport.build(results), StandardCharsets.UTF_8);
        System.out.println("Wrote " + page.toAbsolutePath() + " - open it in a browser.");
    }

    private static void runConsole(ArrayList<FeatureRow> rows) {
        Scanner input = new Scanner(System.in);

        System.out.print(prompt());
        // hasNextLine() ends the loop automatically without causing any crashes,
        // which is more convenient.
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