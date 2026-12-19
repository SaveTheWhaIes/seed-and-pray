package seedandpray;

// A reference interval: start included, end excluded.
public class ReferenceWindow {
    public final int start;
    public final int end;

    public ReferenceWindow(int start, int end) {
        if (start < 0 || end < start) {
            throw new IllegalArgumentException("Invalid reference window");
        }

        this.start = start;
        this.end = end;
    }

    public int length() {
        return end - start;
    }
}