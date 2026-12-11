package seedandpray;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.InputStream;
import org.junit.jupiter.api.Test;

class SequencesTest {

    @Test
    void reverseComplementOfAKnownString() {
        assertEquals("GTACGTACGT", Sequences.reverseComplement("ACGTACGTAC"));
    }

    @Test
    void reverseComplementTwiceIsTheIdentity() {
        String seq = "ACGTTTGCAN";
        assertEquals(seq, Sequences.reverseComplement(Sequences.reverseComplement(seq)));
    }

    @Test
    void anUnknownBaseIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Sequences.reverseComplement("ACGX"));
    }

    @Test
    void theToyFixtureIsOnTheTestClasspath() {
        InputStream in = getClass().getResourceAsStream("/toy.fa");
        assertNotNull(in, "src/test/resources is not reaching the test classpath");
    }
}
