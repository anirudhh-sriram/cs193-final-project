package ballondor;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Reads the raw FBref season csv files and turns them into one StatsEntry Object for every player
 * per season.
 */
public class StatsLoader {

    // FBref's export has two header rows: a row of group labels, then the real column names.
    private static final int GROUP_HEADER_ROW = 1;
    private static final int COLUMN_HEADER_ROW = 2;
    private static final int EXPECTED_COLUMN_COUNT = 27;

    // Columns are read by position because the per-90 section repeats names like "Gls" and "Ast",
    // so looking columns up by name could silently return the wrong one.
    private static final int COL_PLAYER = 1;
    private static final int COL_NATION = 2;
    private static final int COL_POSITION = 3;
    private static final int COL_SQUAD = 4;
    private static final int COL_LEAGUE = 5;
    private static final int COL_AGE = 6;
    private static final int COL_MATCHES = 8;
    private static final int COL_STARTS = 9;
    private static final int COL_MINUTES = 10;
    private static final int COL_GOALS = 12;
    private static final int COL_ASSISTS = 13;
    private static final int COL_NON_PENALTY_GOALS = 15;
    private static final int COL_PLAYER_ID = 26;
    // FBref leaves age blank for a few obscure players. A sentinel keeps them in the data rather
    // than failing the whole load; they have almost no minutes, so a minutes cutoff removes them later.
    public static final int UNKNOWN_AGE = -1;

    public static ArrayList<StatsEntry> loadSeasons(Path rawFolder, int[] seasonEndYears) throws IOException {
        ArrayList<StatsEntry> all = new ArrayList<>();
        for (int seasonEndYear : seasonEndYears) {
            Path file = rawFolder.resolve("fbref_" + seasonEndYear + ".csv");
            all.addAll(loadSeason(file, seasonEndYear));
        }
        return all;
    }

    public static ArrayList<StatsEntry> loadSeason(Path csvPath, int seasonEndYear) throws IOException {
        if (!Files.exists(csvPath)) {
            throw new IOException("Stats file not found: " + csvPath);
        }

        CSVFormat format = CSVFormat.DEFAULT.builder().setTrim(true).build();
        ArrayList<StatsEntry> entries = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8);
             CSVParser parser = format.parse(reader)) {
            for (CSVRecord record : parser) {
                long rowNumber = record.getRecordNumber();
                if (rowNumber == GROUP_HEADER_ROW) {
                    continue;
                }
                if (rowNumber == COLUMN_HEADER_ROW) {
                    checkHeader(record, csvPath);
                    continue;
                }
                addOrMerge(entries, parseRecord(record, seasonEndYear, csvPath));
            }
        }
        return entries;
    }

    // Reading by position is only safe if every file has the same layout, so fail loudly if not.
    private static void checkHeader(CSVRecord record, Path csvPath) {
        boolean layoutMatches = record.size() == EXPECTED_COLUMN_COUNT
                && record.get(COL_PLAYER).equals("Player")
                && record.get(COL_MINUTES).equals("Min")
                && record.get(COL_GOALS).equals("Gls")
                && record.get(COL_ASSISTS).equals("Ast")
                && record.get(COL_NON_PENALTY_GOALS).equals("G-PK");
        if (!layoutMatches) {
            throw new IllegalArgumentException("Unexpected column layout in " + csvPath.getFileName());
        }
    }

    // A player who changed clubs mid-season has one row per club with the same player ID.
    private static void addOrMerge(ArrayList<StatsEntry> entries, StatsEntry newEntry) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).playerId().equals(newEntry.playerId())) {
                entries.set(i, entries.get(i).mergedWith(newEntry));
                return;
            }
        }
        entries.add(newEntry);
    }

    private static StatsEntry parseRecord(CSVRecord record, int seasonEndYear, Path csvPath) {
        try {
            return new StatsEntry(
                    seasonEndYear,
                    record.get(COL_PLAYER_ID),
                    record.get(COL_PLAYER),
                    cleanNation(record.get(COL_NATION)),
                    cleanPosition(record.get(COL_POSITION)),
                    record.get(COL_SQUAD),
                    cleanLeague(record.get(COL_LEAGUE)),
                    parseAge(record.get(COL_AGE)),
                    Integer.parseInt(record.get(COL_MATCHES)),
                    Integer.parseInt(record.get(COL_STARTS)),
                    Integer.parseInt(record.get(COL_MINUTES)),
                    Integer.parseInt(record.get(COL_GOALS)),
                    Integer.parseInt(record.get(COL_ASSISTS)),
                    Integer.parseInt(record.get(COL_NON_PENALTY_GOALS)));
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            // NumberFormatException is a kind of IllegalArgumentException. A short row
            // throws ArrayIndexOutOfBoundsException. Either way, name the file and row.
            throw new IllegalArgumentException("Bad row " + record.getRecordNumber()
                    + " in " + csvPath.getFileName() + ": " + e.getMessage(), e);
        }
    }

    // Changed "us USA" into just "USA".
    // FBref has a lowercase country code at the beginning,
    // but the uppercase code is the useful part.
    private static String cleanNation(String raw) {
        return raw.substring(raw.lastIndexOf(' ') + 1);
    }

    // Changes "eng Premier League" into "Premier League". Same reason as the method above.
    private static String cleanLeague(String raw) {
        return raw.substring(raw.indexOf(' ') + 1);
    }

    // Players with two positions have them glued togethe. For example, "MFFW"
    // the first one, "MF", is the main one.
    private static String cleanPosition(String raw) {
        if (raw.length() > 2) {
            return raw.substring(0, 2);
        } else {
            return raw;
        }
    }

    // In-progress seasons show age as "26-036" (years-days) but finished seasons show just "24".
    private static int parseAge(String raw) {
        if (raw.isEmpty()) {
            return UNKNOWN_AGE;
        }
        return Integer.parseInt(raw.split("-")[0]);
    }
}