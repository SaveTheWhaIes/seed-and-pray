# `Alignment`

> **Goal:** Hold everything one SAM record needs, as the single hand-off from the mapping parts to the writer.

## Context
- **Package:** `seedandpray`
- **Pipeline stage:** Parse → Minimize → Index → Seed → Chain → Extend → **MAPQ** → CLI
- **Upstream:** candidate selection, extension and mapping quality, parts 5 to 7 · **Downstream:** `SamWriter`

## Input → Output
- **In:** read name, FLAG, reference name, 1-based position, MAPQ, CIGAR, and the read's bases and qualities
- **Out:** an immutable record; the writer turns one into one SAM line

## Workflow
1. Part 6 produces the position and the CIGAR from the banded alignment
2. Part 7 fills the MAPQ from the best and second best score, or leaves `MAPQ_UNAVAILABLE`
3. The caller converts its 0-based position to 1-based and sets `FLAG_REVERSE` where the hit is on the minus strand
4. On a reverse strand hit the caller stores the reverse complement of the read with the qualities reversed, because SAM SEQ is reference-forward
5. `SamWriter.write` consumes it

## Usage
```java
Alignment aln = new Alignment(read.name(), Alignment.FLAG_REVERSE, ref.name(),
        pos0 + 1, 60, "100M", rcBases, reversedQuals);
```

## Notes
- `MAPQ_UNAVAILABLE` is 255, which SAM defines as "not available"
- Only FLAG bits 4 and 16 are ever set by this tool: single-end reads, no secondary alignments yet

> Method details: see Javadoc in `Alignment.java`