package seedandpray;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CandidateSelectorTest {
    // check if an empty hit list produces an empty candidate list
    @Test
    void emptyHitsProduceNoCandidates() {
        CandidateSelector selector = new CandidateSelector();
        List<SeedHit> hits = new ArrayList<>();

        List<Candidate> candidates = selector.select(hits);

        assertEquals(0, candidates.size());
    }

    // seed starts at 100 in the reference, and at 0 in the read. So the estimated start of the read is 100 - 0 = 100.
    @Test
    void oneHitProducesOneCandidate() {

        CandidateSelector selector = new CandidateSelector();
        List<SeedHit> hits = new ArrayList<>();
        hits.add(new SeedHit("chr1",100, 0 ,false));

        List<Candidate> candiates = selector.select(hits);
        assertEquals(1, candiates.size());

        Candidate candidate = candiates.get(0);
        assertEquals("chr1", candidate.contigId);
        assertEquals(false, candidate.reverse);
        assertEquals(100, candidate.estimatedStart);
        assertEquals(1, candidate.support);
    }

    // testing if two hits matching the same location (candiate) really create support value of 2
    // different offset, but oriented offset cancels so thei point to the same estimated start
    @Test
    void twoHitsProducesTwoCandidate() {
        CandidateSelector selector = new CandidateSelector();

        List<SeedHit> hits = new ArrayList<>();
        hits.add(new SeedHit("chr1",100, 0 ,false));
        hits.add(new SeedHit("chr1",110, 10 ,false));

        List<Candidate> candidates = selector.select(hits);
        assertEquals(1, candidates.size());

        Candidate candidate = candidates.get(0);
        assertEquals("chr1", candidate.contigId);
        assertEquals(false, candidate.reverse);
        assertEquals(100, candidate.estimatedStart);
        assertEquals(2, candidate.support);
    }
}
