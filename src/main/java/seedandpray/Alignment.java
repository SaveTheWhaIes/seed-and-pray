package seedandpray;

/**
 * One result, as parts 5 to 7 produce it and {@link SamWriter} writes it.
 *
 * @param flag  SAM FLAG. {@link #FLAG_UNMAPPED} and {@link #FLAG_REVERSE}
 *              are the only bits this tool sets.
 * @param pos   1-BASED leftmost position, as SAM requires. Everything inside
 *              the tool is 0-based, so the conversion happens here, in the
 *              caller, and nowhere else.
 * @param mapq  0 to 60, or {@link #MAPQ_UNAVAILABLE} before part 7 exists.
 * @param cigar CIGAR string, or "*" when there is none.
 * @param bases read sequence as ASCII, reference-forward: a reverse strand
 *              hit stores the reverse complement of the read, as SAM
 *              requires.
 * @param quals Phred+33 qualities, reversed with the bases on a reverse
 *              strand hit, same length as bases.
 */
public record Alignment(String readName, int flag, String refName, int pos,
                        int mapq, String cigar, byte[] bases, byte[] quals) {

    public static final int FLAG_UNMAPPED = 4;

    public static final int FLAG_REVERSE = 16;

    public static final int MAPQ_UNAVAILABLE = 255;
}
