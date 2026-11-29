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
 * Reads the trophies CSV, in the format: season_end_year, trophy, winner.
 */
public class TrophyLoader {

    public static ArrayList<TrophyEntry> load(Path csvPath) throws IOException {
        if (!Files.exists(csvPath)) {
            throw new IOException("Trophies file not found: " + csvPath);
        }

        CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setTrim(true).build();
        ArrayList<TrophyEntry> entries = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8);
             CSVParser parser = format.parse(reader)) {
            for (CSVRecord record : parser) {
                entries.add(parseRecord(record));
            }
        }
        return entries;
    }

    private static TrophyEntry parseRecord(CSVRecord record) {
        try {
            TrophyEntry entry = new TrophyEntry(
                    Integer.parseInt(record.get("season_end_year")),
                    record.get("trophy"),
                    record.get("winner"));

            //It's safer to check here itself to ensure that no mispelled trophy name goes forward
            // so that all the trophies are taken into account by the model.
            if (!entry.isKnownTrophy()) {
                throw new IllegalArgumentException("unknown trophy name: " + entry.trophy());
            }
            if (entry.winner().isEmpty()) {
                throw new IllegalArgumentException("winner is blank");
            }
            return entry;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Bad row " + record.getRecordNumber() + " in trophies file: " + e.getMessage(), e);
        }
    }
}