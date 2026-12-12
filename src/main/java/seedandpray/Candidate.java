package seedandpray;

// A possible read location, not a finished alignment.
// The estimated start is the estimated start of the read in the reference, and
// support is the number of seed hits that support this candidate.
public class Candidate {
    public String contigId;
    public boolean reverse;
    public int estimatedStart;
    public int support;

    public Candidate(String contigId, boolean reverse,
                     int estimatedStart, int support) {
        this.contigId = contigId;
        this.reverse = reverse;
        this.estimatedStart = estimatedStart;
        this.support = support;
    }
}
