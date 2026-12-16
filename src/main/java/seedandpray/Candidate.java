package seedandpray;

// A possible read location, not a finished alignment.
// The estimated start is the estimated start of the read in the reference, and
// support is the number of seed hits that support this candidate.

/* A record is a special kind of class in Java that is immutable and has a concise syntax for defining data carriers.
It automatically generates methods like equals(), hashCode(), and toString() based on the fields defined in the record.
*/
/**
 * A record representing a candidate read location.
 * @param contigId The ID of the contig where the candidate is located.
 * @param reverse Whether the candidate is on the reverse strand.
 * @param estimatedStart The estimated start position of the candidate.
 * @param support The number of seed hits that support this candidate.
 */
public record Candidate(String contigId, boolean reverse, int estimatedStart, int support) {
}
