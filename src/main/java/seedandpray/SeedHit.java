package seedandpray;
// stores one seed hit from Pia's lookup, with offsets in the reference and read.
// One matching seed from Pia's lookup. All offsets are 0-based.
public class SeedHit {
    public String contigId; // which ref seq contains match
    public int referenceOffset; // where does the seed start in that ref
    public int orientedReadOffset; // where does the seed dtart in the oriented read
    public boolean reverse; // is the read reverse-complemented?

    public SeedHit(String contigId, int referenceOffset,
                   int orientedReadOffset, boolean reverse) {
        this.contigId = contigId;
        this.referenceOffset = referenceOffset;
        // For reverse hits, this offset is in the reverse-complemented read.
        this.orientedReadOffset = orientedReadOffset;
        this.reverse = reverse;
    }
}
