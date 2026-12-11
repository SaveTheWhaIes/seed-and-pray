package seedandpray;

public final class Sequences {

    private Sequences() {
    }

    public static String reverseComplement(String seq) {
        StringBuilder out = new StringBuilder(seq.length());
        for (int i = seq.length() - 1; i >= 0; i--) {
            out.append(complement(seq.charAt(i)));
        }
        return out.toString();
    }

    private static char complement(char base) {
        return switch (base) {
            case 'A' -> 'T';
            case 'C' -> 'G';
            case 'G' -> 'C';
            case 'T' -> 'A';
            case 'N' -> 'N';
            default -> throw new IllegalArgumentException("not a DNA base: " + base);
        };
    }
}
