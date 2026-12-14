package seedandpray;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FastqReaderTest {

    /** A fixture from src/test/resources, as a real path on disk. */
    private static Path fixture(String name) throws Exception {
        return Path.of(FastqReaderTest.class.getResource("/" + name).toURI());
    }

    private static String text(byte[] bytes) {
        return new String(bytes, StandardCharsets.US_ASCII);
    }

    private static List<Read> readAll(String fixture) throws Exception {
        List<Read> reads = new ArrayList<>();
        FastqReader.forEach(fixture(fixture), reads::add);
        return reads;
    }

    @Test
    void readsEveryRecord() throws Exception {
        List<Read> reads = readAll("three_reads.fq");

        assertEquals(3, reads.size());
        // The name is the first word only, so the comment is dropped.
        assertEquals("r1", reads.get(0).name());
        assertEquals("ACGT", text(reads.get(0).bases()));
        assertEquals("IIII", text(reads.get(0).quals()));
        assertEquals("r3", reads.get(2).name());
        assertEquals("ACGTN", text(reads.get(2).bases()));
        assertEquals("!!!!!", text(reads.get(2).quals()));
    }

    @Test
    void lowerCaseBasesAreFoldedButQualitiesAreNot() throws Exception {
        Read r2 = readAll("three_reads.fq").get(1);

        assertEquals("ACGT", text(r2.bases()));
        assertEquals("HHHH", text(r2.quals()));
    }

    @Test
    void aPlusLineRepeatingTheNameIsAccepted() throws Exception {
        assertEquals("r2", readAll("three_reads.fq").get(1).name());
    }

    @Test
    void aPlusLineRepeatingTheNameWithoutTheCommentIsAccepted() throws Exception {
        // The header is "@r1 first read" and the '+' line only "+r1", which the
        // spec does not allow but real files contain.
        List<Read> reads = readAll("plus_name.fq");

        assertEquals(1, reads.size());
        assertEquals("r1", reads.get(0).name());
    }

    @Test
    void aPlusLineRepeatingAnotherNameIsRejected() throws Exception {
        Path file = fixture("plus_other_name.fq");

        assertThrows(IllegalArgumentException.class, () -> FastqReader.forEach(file, read -> { }));
    }

    @Test
    void anAtSignInAQualityStringIsNotARecordBoundary() throws Exception {
        List<Read> reads = readAll("tricky_quals.fq");

        assertEquals(2, reads.size());
        assertEquals("@@@@IIII@@", text(reads.get(0).quals()));
        assertEquals("ACGTACGTAC", text(reads.get(0).bases()));
        assertEquals("r2", reads.get(1).name());
    }

    @Test
    void aTruncatedFinalRecordIsRejected() throws Exception {
        Path file = fixture("truncated.fq");

        assertThrows(IllegalArgumentException.class, () -> FastqReader.forEach(file, read -> { }));
    }

    @Test
    void basesAndQualitiesOfDifferentLengthAreRejected() throws Exception {
        Path file = fixture("mismatch.fq");

        assertThrows(IllegalArgumentException.class, () -> FastqReader.forEach(file, read -> { }));
    }
}
