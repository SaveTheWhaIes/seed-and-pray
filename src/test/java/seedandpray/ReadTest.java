package seedandpray;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ReadTest {

    private static byte[] ascii(String s) {
        return s.getBytes(StandardCharsets.US_ASCII);
    }

    @Test
    void basesAndQualitiesOfEqualLengthAreAccepted() {
        Read read = new Read("r1", ascii("ACGT"), ascii("IIII"));
        assertEquals(4, read.length());
    }

    @Test
    void desynchronisedBasesAndQualitiesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Read("r1", ascii("ACGT"), ascii("III")));
    }
}
