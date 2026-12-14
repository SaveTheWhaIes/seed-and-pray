package seedandpray;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Part 1: FASTA input. */
public final class FastaReader {

    private FastaReader() {
    }

    /**
     * Reads every record of a FASTA file. The reference is loaded whole,
     * because the index is built from it in one pass.
     *
     * <p>Sequences may be split over any number of lines. Bases are
     * normalised by {@link Bases#fold(byte)}. The record name is the first
     * word of the header line without the '&gt;'.
     *
     * @throws IllegalArgumentException if the first non-blank line is not a
     *         header, if a header has no sequence, or if a base is not a
     *         nucleotide
     */
    public static List<Sequence> readAll(Path file) throws IOException {
        throw new UnsupportedOperationException("not implemented");
    }
}
