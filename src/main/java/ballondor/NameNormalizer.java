package ballondor;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Turns player names into a comparable form so that "Vinícius Júnior" from Wikipedia
 * and "Vinicius Junior" from FBref count as the same player.
 */
public class NameNormalizer {

    // Compiled once: String.replaceAll recompiles its pattern on every call, which adds up
    // when thousands of names are normalized during the join.
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");

    public static String normalize(String name) {
        String lower = name.toLowerCase(Locale.ROOT);

        // Letters like ø and ł are separate letters, not an accent on o or l,
        // so the accent-stripping below would leave them unchanged.
        lower = lower.replace("ø", "o").replace("ł", "l").replace("đ", "d")
                .replace("ı", "i").replace("ß", "ss").replace("æ", "ae").replace("œ", "oe");

        // NFD splits "é" into "e" plus a separate accent mark, which is then removed.
        String decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD);
        String withoutAccents = COMBINING_MARKS.matcher(decomposed).replaceAll("");

        // Hyphens, apostrophes, and dots vary between sources, like N'Golo vs N’Golo, so treat all as spaces.
        return NON_ALPHANUMERIC.matcher(withoutAccents).replaceAll(" ").trim();
    }
}