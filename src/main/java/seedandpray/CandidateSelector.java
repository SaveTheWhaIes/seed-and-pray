package seedandpray;

import java.util.List;
import java.util.ArrayList;

// main class for selecting candidate read locations from seed hits. The
// Input is a list of seed hits,
// List<Candiatee> Returns a list of possible mapping locations

// list<SeedhHit> Its input is a list of seed matches
public class CandidateSelector {

    public List<Candidate> select(List<SeedHit> hits) {
        List<Candidate> candidates = new ArrayList<>();

        /*
        for each SeedHit in hits, call the current on hit."
        for each hit, calcute its estimated read start, create a candiate with support 1 and add it to results
         */
        for (SeedHit hit : hits) {
            int estimatedStart = hit.referenceOffset - hit.orientedReadOffset;

            boolean found = false;
            for (Candidate candidate : candidates) {
                if (candidate.contigId.equals(hit.contigId) &&
                        candidate.reverse == hit.reverse &&
                        candidate.estimatedStart == estimatedStart) {
                    candidate.support++;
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

        return candidates;
        }
}
