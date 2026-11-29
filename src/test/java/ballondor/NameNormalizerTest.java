package ballondor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NameNormalizerTest {

    @Test
    void accentsAreStripped() {
        assertEquals("mbappe", NameNormalizer.normalize("Mbappé"));
        assertEquals("vinicius junior", NameNormalizer.normalize("Vinícius Júnior"));
    }

    @Test
    void lettersWithoutAccentMarksAreHandled() {
        assertEquals("odegaard", NameNormalizer.normalize("Ødegaard"));
    }

    @Test
    void punctuationAndExtraSpacesAreIgnored() {
        assertEquals("n golo kante", NameNormalizer.normalize("N'Golo Kanté"));
        assertEquals("son heung min", NameNormalizer.normalize("Son Heung-min"));
        assertEquals("luka modric", NameNormalizer.normalize("  Luka  Modrić "));
    }
}