package seedandpray;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class BasesTest {

    private static byte[] ascii(String s) {
        return s.getBytes(StandardCharsets.US_ASCII);
    }

    private static String text(byte[] b) {
        return new String(b, StandardCharsets.US_ASCII);
    }

    @Test
    void upperCaseNucleotidesPassThrough() {
        assertEquals("ACGTN", text(Bases.foldAll(ascii("ACGTN"))));
    }

    @Test
    void lowerCaseIsFoldedToUpperCase() {
        assertEquals("ACGTN", text(Bases.foldAll(ascii("acgtn"))));
    }

    @Test
    void iupacAmbiguityCodesBecomeN() {
        assertEquals("NNNNNNNNNN", text(Bases.foldAll(ascii("RYSWKMBDHV"))));
    }

    @Test
    void lowerCaseIupacAlsoBecomesN() {
        assertEquals("NNN", text(Bases.foldAll(ascii("ryw"))));
    }

    @Test
    void uracilIsRejected() {
        // Deliberate difference from minimap2, which folds U to T. See docs/formats.md.
        assertThrows(IllegalArgumentException.class, () -> Bases.fold((byte) 'U'));
    }

    @Test
    void aNonNucleotideIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Bases.fold((byte) 'X'));
        assertThrows(IllegalArgumentException.class, () -> Bases.fold((byte) '-'));
        assertThrows(IllegalArgumentException.class, () -> Bases.fold((byte) '>'));
    }

    @Test
    void aHighByteIsRejectedAndDoesNotIndexOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> Bases.fold((byte) 0xC3));
    }

    @Test
    void codesAreAcgtInThatOrder() {
        assertEquals(0, Bases.code((byte) 'A'));
        assertEquals(1, Bases.code((byte) 'C'));
        assertEquals(2, Bases.code((byte) 'G'));
        assertEquals(3, Bases.code((byte) 'T'));
    }

    @Test
    void everythingAmbiguousSharesOneCode() {
        assertEquals(Bases.AMBIGUOUS, Bases.code((byte) 'N'));
        assertEquals(Bases.AMBIGUOUS, Bases.code((byte) 'R'));
        assertEquals(Bases.AMBIGUOUS, Bases.code((byte) 'X'));
    }
}
