package seedandpray;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

/** Part 1: FASTQ input. */
public final class FastqReader {

    private FastqReader() {
    }

    /**
     * Streams the records of a FASTQ file, holding one at a time, because the
     * study runs up to a million reads.
     *
     * <p>A fresh {@link Read} is built per record, so the action may keep the
     * one it is given. Bases are normalised by {@link Bases#fold(byte)}; the
     * quality bytes are passed through untouched.
     *
     * @throws IllegalArgumentException on a record that is not four lines, on
     *         a '+' line that neither is bare nor repeats the name, on bases
     *         and qualities of different length, or on a base that is not a
     *         nucleotide
     */
    public static void forEach(Path file, Consumer<Read> action) throws IOException {
        throw new UnsupportedOperationException("not implemented");
    }
}
