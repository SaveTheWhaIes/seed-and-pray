package seedandpray;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.ArrayList;
import java.util.List;
class ReferenceWindowTest {

    @Test
    void windowCoversReadAndPossibleStartRange() {
        CandidateSelector selector = new CandidateSelector(2);
        Candidate candidate = new Candidate("chr1", false, 100, 2);

        ReferenceWindow window = selector.referenceWindow(
                candidate,
                50,
                1000,
                10
        );

        assertEquals(90, window.start);
        assertEquals(162, window.end);
        assertEquals(72, window.length());
    }
    @Test
    void windowIsClippedAtContigStart() {
        CandidateSelector selector = new CandidateSelector(2);
        Candidate candidate = new Candidate("chr1", false, 3, 1);

        ReferenceWindow window = selector.referenceWindow(
                candidate, 50, 1000, 10
        );

        assertEquals(0, window.start);
        assertEquals(65, window.end);
        assertEquals(65, window.length());
    }
    @Test
    void windowIsClippedAtContigEnd() {
        CandidateSelector selector = new CandidateSelector(2);
        Candidate candidate = new Candidate("chr1", false, 970, 1);

        ReferenceWindow window = selector.referenceWindow(
                candidate, 50, 1000, 10
        );

        assertEquals(960, window.start);
        assertEquals(1000, window.end);
        assertEquals(40, window.length());
    }

    //neg estimated start is not invalid, but the window should be clipped at 0
    // keeping the window length positive is important for candidate selection, so we should test that
    @Test
    void negativeEstimatedStartCanStillProduceAnOverlappingWindow() {
        CandidateSelector selector = new CandidateSelector(2);
        Candidate candidate = new Candidate("chr1", false, -5, 1);

        ReferenceWindow window = selector.referenceWindow(
                candidate, 50, 1000, 10
        );

        assertEquals(0, window.start);
        assertEquals(57, window.end);
        assertEquals(57, window.length());
    }

    // empty window are valid but we skip them in candidate selection, so we don't need to test them here
    @Test
    void windowEntirelyAfterContigIsEmpty() {
        CandidateSelector selector = new CandidateSelector(2);
        Candidate candidate = new Candidate("chr1", false, 1100, 1);

        ReferenceWindow window = selector.referenceWindow(
                candidate, 50, 1000, 10
        );

        assertEquals(1000, window.start);
        assertEquals(1000, window.end);
        assertEquals(0, window.length());
    }

    // empty window are valid but we skip them in candidate selection, so we don't need to test them here
    @Test
    void windowEntirelyBeforeContigIsEmpty() {
        CandidateSelector selector = new CandidateSelector(2);
        Candidate candidate = new Candidate("chr1", false, -100, 1);

        ReferenceWindow window = selector.referenceWindow(
                candidate, 50, 1000, 10
        );

        assertEquals(0, window.start);
        assertEquals(0, window.end);
        assertEquals(0, window.length());
    }

    //negative length or padding are invalid input
    @Test
    void negativeWindowArgumentsAreRejected() {
        CandidateSelector selector = new CandidateSelector(2);
        Candidate candidate = new Candidate("chr1", false, 100, 1);

        assertThrows(IllegalArgumentException.class, () -> {
            selector.referenceWindow(candidate, -1, 1000, 10);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            selector.referenceWindow(candidate, 50, -1, 10);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            selector.referenceWindow(candidate, 50, 1000, -1);
        });
    }
    //ref window itselve must prevent negative statrt and end < start
    @Test
    void invalidReferenceWindowEndpointsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ReferenceWindow(-1, 10);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new ReferenceWindow(10, 5);
        });
    }

    /*
    hits arrive out of estimated order
    nearby starts combine within tolerance
    an exact  duplicate contributes no extra support
    the stronger candidates come first
    selected candidate produces expexted reference window
     */

    @Test
    void selectedCandidateProducesExpectedReferenceWindow() {
        CandidateSelector selector = new CandidateSelector(2);
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 300, 0, false));
        hits.add(new SeedHit("chr2", 102, 0, false));
        hits.add(new SeedHit("chr2", 110, 10, false));
        hits.add(new SeedHit("chr2", 102, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(2, candidates.size());

        Candidate best = candidates.get(0);

        assertEquals("chr2", best.contigId());
        assertEquals(false, best.reverse());
        assertEquals(100, best.estimatedStart());
        assertEquals(2, best.support());

        ReferenceWindow window = selector.referenceWindow(
                best, 50, 1000, 10
        );

        assertEquals(90, window.start);
        assertEquals(162, window.end);
        assertEquals(72, window.length());
    }
}