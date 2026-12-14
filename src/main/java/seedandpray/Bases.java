package seedandpray;

import java.util.Arrays;

/**
 * Base normalisation and encoding, shared by every part.
 *
 * <p>See {@code docs/formats.md}. Sequence crosses part boundaries as ASCII
 * bytes. The numeric codes from {@link #code(byte)} are internal to the k-mer
 * encoder of part 2 and never appear in a signature between parts.
 */
public final class Bases {

    /** Code of an ambiguous base. No k-mer may contain one. */
    public static final int AMBIGUOUS = 4;

    /** 0 means "not a nucleotide" and is what {@link #fold} rejects on. */
    private static final byte[] FOLD = new byte[256];

    private static final int[] CODE = new int[256];

    static {
        Arrays.fill(CODE, AMBIGUOUS);
        put('A', 'A', 0);
        put('C', 'C', 1);
        put('G', 'G', 2);
        put('T', 'T', 3);
        put('N', 'N', AMBIGUOUS);
        for (char iupac : "RYSWKMBDHV".toCharArray()) {
            put(iupac, 'N', AMBIGUOUS);
        }
    }

    private Bases() {
    }

    private static void put(char upper, char folded, int code) {
        char lower = Character.toLowerCase(upper);
        FOLD[upper] = (byte) folded;
        FOLD[lower] = (byte) folded;
        CODE[upper] = code;
        CODE[lower] = code;
    }

    /**
     * Normalises one raw input byte: case folded to upper case, an IUPAC
     * ambiguity code other than N folded to N.
     *
     * @throws IllegalArgumentException on anything that is not a nucleotide,
     *         U included, so an RNA FASTA fails loudly rather than silently
     *         becoming a run of N
     */
    public static byte fold(byte raw) {
        byte folded = FOLD[raw & 0xFF];
        if (folded == 0) {
            int value = raw & 0xFF;
            throw new IllegalArgumentException(
                    "not a nucleotide: '" + (char) value + "' (byte " + value + ")");
        }
        return folded;
    }

    /** Folds every byte of {@code raw} in place and returns it. */
    public static byte[] foldAll(byte[] raw) {
        for (int i = 0; i < raw.length; i++) {
            raw[i] = fold(raw[i]);
        }
        return raw;
    }

    /**
     * A, C, G, T to 0, 1, 2, 3 and anything ambiguous to {@link #AMBIGUOUS}.
     * Internal to part 2, see {@code docs/formats.md}.
     */
    public static int code(byte base) {
        return CODE[base & 0xFF];
    }
}
