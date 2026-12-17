package seedandpray;

/**
 * One reference sequence. Bases are ASCII, upper case, see
 * {@code docs/formats.md}.
 *
 * <p>The record holds the array and does not copy it, so {@code equals} and
 * {@code hashCode} compare the array by identity. In tests compare
 * {@code new String(bases, StandardCharsets.US_ASCII)}, not the record.
 *
 * @param name the first word of the FASTA header, without the '&gt;'
 */
public record Sequence(String name, byte[] bases) {

    public int length() {
        return bases.length;
    }
}
