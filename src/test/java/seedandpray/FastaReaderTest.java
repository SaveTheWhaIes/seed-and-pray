package seedandpray;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class FastaReaderTest {

    /** A fixture from src/test/resources, as a real path on disk. */
    private static Path fixture(String name) throws Exception {
        return Path.of(FastaReaderTest.class.getResource("/" + name).toURI());
    }

    private static String text(byte[] bases) {
        return new String(bases, StandardCharsets.US_ASCII);
    }

    @Test
    void readsTheToyFixture() throws Exception {
        List<Sequence> refs = FastaReader.readAll(fixture("toy.fa"));

        assertEquals(1, refs.size());
        assertEquals("toy", refs.get(0).name());
        assertEquals("ACGTACGTAC", text(refs.get(0).bases()));
    }

    @Test
    void readsTwoRecordsAndJoinsWrappedLines() throws Exception {
        List<Sequence> refs = FastaReader.readAll(fixture("two_records.fa"));

        assertEquals(2, refs.size());
        // The name is the first word only, so the comment is dropped.
        assertEquals("chr1", refs.get(0).name());
        assertEquals("ACGT", text(refs.get(0).bases()));
        assertEquals("chr2", refs.get(1).name());
        assertEquals("AAAACCCCGG", text(refs.get(1).bases()));
        assertEquals(10, refs.get(1).length());
    }

    @Test
    void softMaskedLowerCaseIsFoldedToUpperCase() throws Exception {
        List<Sequence> refs = FastaReader.readAll(fixture("lowercase.fa"));

        assertEquals("ACGTACGT", text(refs.get(0).bases()));
    }

    @Test
    void iupacAmbiguityCodesBecomeN() throws Exception {
        List<Sequence> refs = FastaReader.readAll(fixture("iupac.fa"));

        assertEquals("ACNNGT", text(refs.get(0).bases()));
    }

    @Test
    void aSequenceBeforeTheFirstHeaderIsRejected() throws Exception {
        Path file = fixture("headerless.fa");

        assertThrows(IllegalArgumentException.class, () -> FastaReader.readAll(file));
    }

    @Test
    void aRecordWithoutSequenceIsRejected() throws Exception {
        Path file = fixture("empty_record.fa");

        assertThrows(IllegalArgumentException.class, () -> FastaReader.readAll(file));
    }
}
