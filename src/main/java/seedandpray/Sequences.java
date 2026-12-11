package seedandpray;

public final class Sequences {

    private Sequences() {
    }

    /**
     * Reverse complement of a DNA sequence. Lowercase input is accepted and the
     * result is always uppercase.
     */
    public static String reverseComplement(String seq) {
        StringBuilder out = new StringBuilder(seq.length());
        for (int i = seq.length() - 1; i >= 0; i--) {
            out.append(complement(seq.charAt(i)));
        }
        return out.toString();
    }

    private static char complement(char base) {
        return switch (base) {
            case 'A', 'a' -> 'T';
            case 'C', 'c' -> 'G';
            case 'G', 'g' -> 'C';
            case 'T', 't' -> 'A';
            case 'N', 'n' -> 'N';
            default -> throw new IllegalArgumentException("not a DNA base: " + base);
        };
    }
}
