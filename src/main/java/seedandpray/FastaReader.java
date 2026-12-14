package seedandpray;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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
        List<Sequence> refs = new ArrayList<>();
        // ISO-8859-1 maps every byte to the char of the same value, so a
        // stray byte reaches Bases.fold unchanged and is named in the error.
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.ISO_8859_1)) {
            String name = null;
            ByteArrayOutputStream bases = new ByteArrayOutputStream();
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                if (line.charAt(0) == '>') {
                    if (name != null) {
                        refs.add(record(name, bases));
                        bases.reset();
                    }
                    name = headerName(line);
                } else {
                    if (name == null) {
                        throw new IllegalArgumentException(
                                file + ": sequence before the first header line");
                    }
                    for (byte raw : line.getBytes(StandardCharsets.ISO_8859_1)) {
                        bases.write(Bases.fold(raw));
                    }
                }
            }
            if (name == null) {
                throw new IllegalArgumentException(file + ": not a FASTA file, no header found");
            }
            refs.add(record(name, bases));
        }
        return refs;
    }

    private static Sequence record(String name, ByteArrayOutputStream bases) {
        if (bases.size() == 0) {
            throw new IllegalArgumentException("FASTA record '" + name + "' has no sequence");
        }
        return new Sequence(name, bases.toByteArray());
    }

    /** The first word of a header line, without the '&gt;'. */
    private static String headerName(String header) {
        String rest = header.substring(1).trim();
        if (rest.isEmpty()) {
            throw new IllegalArgumentException("FASTA header with no name: " + header);
        }
        return rest.split("\\s+", 2)[0];
    }
}
