package seedandpray;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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
        // ISO-8859-1 maps every byte to the char of the same value, so a
        // stray byte reaches Bases.fold unchanged and is named in the error.
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.ISO_8859_1)) {
            long record = 0;
            String header;
            while ((header = in.readLine()) != null) {
                if (header.isBlank()) {
                    continue;
                }
                record++;
                if (header.charAt(0) != '@') {
                    throw new IllegalArgumentException(problem(file, record,
                            "does not start with '@': " + header));
                }
                String title = header.substring(1);
                if (title.isEmpty()) {
                    throw new IllegalArgumentException(problem(file, record, "has no name"));
                }
                String name = title.split("\\s+", 2)[0];

                String baseLine = line(in, file, record, "sequence");
                String plusLine = line(in, file, record, "'+' separator");
                String qualLine = line(in, file, record, "quality");

                if (plusLine.isEmpty() || plusLine.charAt(0) != '+') {
                    throw new IllegalArgumentException(problem(file, record,
                            "third line is not a '+' separator: " + plusLine));
                }

                String repeated = plusLine.substring(1);
                if (!repeated.isEmpty() && !repeated.equals(title) && !repeated.equals(name)) {
                    throw new IllegalArgumentException(problem(file, record,
                            "'+' line repeats a different name: " + plusLine));
                }

                byte[] bases = Bases.foldAll(baseLine.getBytes(StandardCharsets.ISO_8859_1));
                byte[] quals = qualLine.getBytes(StandardCharsets.ISO_8859_1);
                action.accept(new Read(name, bases, quals));
            }
        }
    }

    /** The next line of a record, which must exist: a record is four lines. */
    private static String line(BufferedReader in, Path file, long record, String what)
            throws IOException {
        String line = in.readLine();
        if (line == null) {
            throw new IllegalArgumentException(problem(file, record,
                    "ends before its " + what + " line"));
        }
        return line;
    }

    private static String problem(Path file, long record, String what) {
        return file + ": record " + record + " " + what;
    }
}
