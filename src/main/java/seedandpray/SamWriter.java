package seedandpray;

import java.io.Closeable;
import java.io.IOException;
import java.io.Writer;
import java.util.List;

/** Part 1: SAM output. See {@code docs/formats.md}. */
public final class SamWriter implements Closeable {

    /**
     * Writes the header at once, so the {@code @SQ} lengths come from the
     * sequences given here and cannot drift from the records written later.
     *
     * @param refs every reference the records may name, in the order they
     *             should appear in the header
     */
    public SamWriter(Writer out, List<Sequence> refs) {
        throw new UnsupportedOperationException("not implemented");
    }

    /** Writes one record: eleven mandatory fields, tab separated. */
    public void write(Alignment aln) {
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    public void close() throws IOException {
        throw new UnsupportedOperationException("not implemented");
    }
}
