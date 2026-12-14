package seedandpray;

/**
 * One FASTQ record. Bases are ASCII, upper case; qualities are the raw
 * Phred+33 bytes as they stood in the file. See {@code docs/formats.md}.
 *
 * <p>Array fields, so the same caveat on {@code equals} as {@link Sequence}.
 *
 * @param name the read name, without the '@' and without the comment after
 *             the first space
 */
public record Read(String name, byte[] bases, byte[] quals) {

    public Read {
        if (bases.length != quals.length) {
            throw new IllegalArgumentException("read " + name + ": " + bases.length
                    + " bases but " + quals.length + " quality values");
        }
    }

    public int length() {
        return bases.length;
    }
}
