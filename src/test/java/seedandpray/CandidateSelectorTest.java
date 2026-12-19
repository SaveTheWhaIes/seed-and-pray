package seedandpray;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
        assertEquals("chr1", candidate.contigId());
        assertEquals(false, candidate.reverse());
        assertEquals(100, candidate.estimatedStart());
        assertEquals(1, candidate.support());
    }

    // testing if two hits matching the same location (candiate) really create support value of 2
    // different offset, but oriented offset cancels so thei point to the same estimated start
    @Test
    void twoHitsAtSameSTartProducesOneCandidate() {
        CandidateSelector selector = new CandidateSelector();

        List<SeedHit> hits = new ArrayList<>();
        hits.add(new SeedHit("chr1",100, 0 ,false));
        hits.add(new SeedHit("chr1",110, 10 ,false));

        List<Candidate> candidates = selector.select(hits);
        assertEquals(1, candidates.size());

        Candidate candidate = candidates.get(0);
        assertEquals("chr1", candidate.contigId());
        assertEquals(false, candidate.reverse());
        assertEquals(100, candidate.estimatedStart());
        assertEquals(2, candidate.support());
    }

    // Testing if two hits on different contigs dont merge
    @Test
    void hitsOnDifferentContigsStaySeparate() {
        CandidateSelector selector = new CandidateSelector();
        List<SeedHit> hits = new ArrayList<>();
        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr2", 100, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(2, candidates.size());
        assertEquals("chr1", candidates.get(0).contigId());
        assertEquals("chr2", candidates.get(1).contigId());
        assertEquals(1, candidates.get(0).support());
        assertEquals(1, candidates.get(1).support());
    }
    // test for forward- and reverse-strand hits stay separate, even whe ntheir contig and estimated start match
    @Test
    void hitsOnDifferentStrandsStaySeparate() {
        CandidateSelector selector = new CandidateSelector();
        List<SeedHit> hits = new ArrayList<>();
        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr1", 100, 0, true));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(2, candidates.size());
        assertEquals(false, candidates.get(0).reverse());
        assertEquals(true, candidates.get(1).reverse());
        assertEquals(1, candidates.get(0).support());
        assertEquals(1, candidates.get(1).support());
    }
    // different estimated starts must reamin separate candidates, even if they are on the same contig and strand
    @Test
    void hitsAtDifferentStartsStaySeparate() {
        CandidateSelector selector = new CandidateSelector();
        List<SeedHit> hits = new ArrayList<>();
        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr1", 200, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(2, candidates.size());
        assertEquals(100, candidates.get(0).estimatedStart());
        assertEquals(200, candidates.get(1).estimatedStart());
        assertEquals(1, candidates.get(0).support());
        assertEquals(1, candidates.get(1).support());
    }


    //report straongest candidate first.
    @Test
    void strongestSupportedCandidateComesFirst() {
        CandidateSelector selector = new CandidateSelector();
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr2", 200, 0, false));
        hits.add(new SeedHit("chr2", 210, 10, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(2, candidates.size());
        assertEquals("chr2", candidates.get(0).contigId());
        assertEquals(2, candidates.get(0).support());
        assertEquals("chr1", candidates.get(1).contigId());
        assertEquals(1, candidates.get(1).support());
    }

    //prevent duplicated seeds from inflating support values. Two identical hits should only count as one.
    @Test
    void duplicateHitsCountOnlyOnce() {
        CandidateSelector selector = new CandidateSelector();
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr1", 100, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(1, candidates.size());
        assertEquals(1, candidates.get(0).support());
    }

    // different seed supporting the same start count seperately, but repeating an earlier seed should not increase support.
    @Test
    void duplicateHitsCountOnlyOnceWhenSeparated() {
        CandidateSelector selector = new CandidateSelector();
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr1", 110, 10, false));
        hits.add(new SeedHit("chr1", 100, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(1, candidates.size());
        assertEquals(2, candidates.get(0).support());
    }

    // test that candidates within the tolerance are merged into one candidate
    @Test
    void nearbyStartsMergeWithinTolerance() {
        CandidateSelector selector = new CandidateSelector(2);
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr1", 102, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(1, candidates.size());
        assertEquals(100, candidates.get(0).estimatedStart());
        assertEquals(2, candidates.get(0).support());
    }

    // test that candidates within the tolerance are merged into one candidate, even if the larger start comes first/
    @Test
    void nearbyStartsMergeWhenLargerStartComesFirst() {
        CandidateSelector selector = new CandidateSelector(2);
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 102, 0, false));
        hits.add(new SeedHit("chr1", 100, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(1, candidates.size());
        assertEquals(100, candidates.get(0).estimatedStart());
        assertEquals(2, candidates.get(0).support());
    }

    @Test
    void startsBeyondToleranceStaySeparate() {
        CandidateSelector selector = new CandidateSelector(2);
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr1", 103, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(2, candidates.size());
        assertEquals(100, candidates.get(0).estimatedStart());
        assertEquals(103, candidates.get(1).estimatedStart());
        assertEquals(1, candidates.get(0).support());
        assertEquals(1, candidates.get(1).support());
    }
    //nearby hits cannot form an overly wide chain
    @Test
    void nearbyHitsDoNotChainBeyondTolerance() {
        CandidateSelector selector = new CandidateSelector(2);
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 104, 0, false));
        hits.add(new SeedHit("chr1", 102, 0, false));
        hits.add(new SeedHit("chr1", 100, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(2, candidates.size());

        assertEquals(100, candidates.get(0).estimatedStart());
        assertEquals(2, candidates.get(0).support());

        assertEquals(104, candidates.get(1).estimatedStart());
        assertEquals(1, candidates.get(1).support());
    }

    @Test
    void negativeToleranceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> {
            new CandidateSelector(-1);
        });
    }

    @Test
    void toleranceDoesNotMergeDifferentContigsOrStrands() {
        CandidateSelector selector = new CandidateSelector(2);
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr2", 101, 0, false));
        hits.add(new SeedHit("chr1", 102, 0, true));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(3, candidates.size());

        assertEquals("chr1", candidates.get(0).contigId());
        assertEquals(false, candidates.get(0).reverse());
        assertEquals(100, candidates.get(0).estimatedStart());

        assertEquals("chr2", candidates.get(1).contigId());
        assertEquals(false, candidates.get(1).reverse());
        assertEquals(101, candidates.get(1).estimatedStart());

        assertEquals("chr1", candidates.get(2).contigId());
        assertEquals(true, candidates.get(2).reverse());
        assertEquals(102, candidates.get(2).estimatedStart());

        for (Candidate candidate : candidates) {
            assertEquals(1, candidate.support());
        }
    }

    @Test
    void duplicatesDoNotInflateSupportWithTolerance() {
        CandidateSelector selector = new CandidateSelector(2);
        List<SeedHit> hits = new ArrayList<>();

        hits.add(new SeedHit("chr1", 102, 0, false));
        hits.add(new SeedHit("chr1", 100, 0, false));
        hits.add(new SeedHit("chr1", 102, 0, false));
        hits.add(new SeedHit("chr1", 100, 0, false));

        List<Candidate> candidates = selector.select(hits);

        assertEquals(1, candidates.size());
        assertEquals(100, candidates.get(0).estimatedStart());
        assertEquals(2, candidates.get(0).support());
    }

    @Test
    void selectingCandidatesDoesNotReorderInputHits() {
        CandidateSelector selector = new CandidateSelector(2);
        List<SeedHit> hits = new ArrayList<>();

        SeedHit largerStart = new SeedHit("chr1", 102, 0, false);
        SeedHit smallerStart = new SeedHit("chr1", 100, 0, false);

        hits.add(largerStart);
        hits.add(smallerStart);

        List<SeedHit> originalOrder = new ArrayList<>(hits);

        selector.select(hits);

        assertEquals(originalOrder, hits);
    }
}
