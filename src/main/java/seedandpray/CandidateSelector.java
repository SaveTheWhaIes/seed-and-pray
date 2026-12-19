package seedandpray;

import java.util.List;
import java.util.ArrayList;

// main class for selecting candidate read locations from seed hits. The
// Input is a list of seed hits,
// List<Candiatee> Returns a list of possible mapping locations

// list<SeedhHit> Its input is a list of seed matches
public class CandidateSelector {

    // tolerance is the maximum distance between two hits to be considered as supporting the same candidate
    private final int tolerance;

    public CandidateSelector() {
        this(0);
    }

    public CandidateSelector(int tolerance) {
        if (tolerance < 0) {
            throw new IllegalArgumentException("Tolerance must not be negative");
        }

        this.tolerance = tolerance;
    }

    public ReferenceWindow referenceWindow(
            Candidate candidate,
            int readLength,
            int referenceLength,
            int padding) {

        if (readLength < 0 || referenceLength < 0 || padding < 0) {
            throw new IllegalArgumentException(
                    "Lengths and padding must not be negative");
        }

        long proposedStart = (long) candidate.estimatedStart() - padding;

        long proposedEnd = (long) candidate.estimatedStart()
                + tolerance
                + readLength
                + padding;

        int start = (int) Math.max(
                0L,
                Math.min((long) referenceLength, proposedStart)
        );

        int end = (int) Math.max(
                0L,
                Math.min((long) referenceLength, proposedEnd)
        );

        return new ReferenceWindow(start, end);
    }
    public List<Candidate> select(List<SeedHit> hits) {
        List<Candidate> candidates = new ArrayList<>();
        // remembering hits we have already seen to avoid duplicates
        List<SeedHit> seenHits = new ArrayList<>();
        /*
        for each SeedHit in hits, call the current on hit."
        for each hit, calcute its estimated read start, create a candiate with support 1 and add it to results
         */

        //order hits by estimated start position acending
        List<SeedHit> sortedHits = new ArrayList<>(hits);

        for (int i = 0; i < sortedHits.size(); i++) {
            for (int j = i + 1; j < sortedHits.size(); j++) {
                SeedHit first = sortedHits.get(i);
                SeedHit second = sortedHits.get(j);

                // avoiding integer overflow by casting to long before subtraction
                long firstStart =
                        (long) first.referenceOffset - first.orientedReadOffset;
                long secondStart =
                        (long) second.referenceOffset - second.orientedReadOffset;

                if (secondStart < firstStart) {
                    sortedHits.set(i, second);
                    sortedHits.set(j, first);
                }
            }
        }


        for (SeedHit hit : sortedHits) {
            int estimatedStart = hit.referenceOffset - hit.orientedReadOffset;

            boolean duplicate = false;

            for (SeedHit seen : seenHits) {
                if (seen.contigId.equals(hit.contigId) &&
                        seen.reverse == hit.reverse &&
                        seen.referenceOffset == hit.referenceOffset &&
                        seen.orientedReadOffset == hit.orientedReadOffset) {
                    duplicate = true;
                    break;
                }
            }

            if (duplicate) {
                continue;
            }

            seenHits.add(hit);

            boolean found = false;
            for (int i = 0; i < candidates.size(); i++) {
                Candidate candidate = candidates.get(i);


                long distance = (long) estimatedStart - candidate.estimatedStart();

                if (candidate.contigId().equals(hit.contigId) &&
                        candidate.reverse() == hit.reverse &&
                        distance >= 0 &&
                        distance <= tolerance) {


                    Candidate updated = new Candidate(
                            candidate.contigId(),
                            candidate.reverse(),
                            candidate.estimatedStart(),
                            candidate.support() + 1
                    );

                    candidates.set(i, updated);
                    found = true;
                    break;
                }
            }
            if (!found) {
                Candidate candidate = new Candidate(
                        hit.contigId,
                        hit.reverse,
                        estimatedStart,
                        1
                    );

                candidates.add(candidate);
            }
        }
        // sort candidates by support value in descending order
        for (int i = 0; i < candidates.size(); i++) {
            for (int j = i + 1; j < candidates.size(); j++) {
                if (candidates.get(j).support() > candidates.get(i).support()) {
                    Candidate temporary = candidates.get(i);
                    candidates.set(i, candidates.get(j));
                    candidates.set(j, temporary);
                }
            }
        }

        return candidates;
    }
}
