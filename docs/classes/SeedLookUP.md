# `SeedLookup`

> **Goal:** Find, for one read, all places in the reference that share a minimizer with it, so that chaining knows where the read could come from.

## Context
- **Package:** `seedandpray`
- **Pipeline stage:** Parse → Minimize → Index → **Seed** → Chain → Extend → MAPQ → CLI
- **Upstream:** `Read` from `FastqReader`, `MinimizerExtractor` (part 2) and `MinimizerIndex` (part 3) · **Downstream:** chaining (part 5)

## Input → Output
- **In:** one `Read` (FASTQ), the `MinimizerIndex` of the reference, plus `int k` and `int w`, the same values used for the index
- **Out:** `List<Seed>`, where `record Seed(int readPos, int seqId, int refPos, boolean reverse)` links a position in the read to a position in a reference sequence and says whether the read maps to the reverse strand

## Workflow
1. Computes the minimizers of the read with `MinimizerExtractor`
2. Looks up each minimizer hash in the index
3. Creates one `Seed` per hit; the strand is the read minimizer's strand XOR the hit's strand
4. Passes the seeds to chaining

## Usage
```java
List<Seed> seeds = SeedLookup.find(read, index, k, w);
```

## Notes
- Read and reverse complement are covered in one pass, because minimizers are canonical and the strand comes from the XOR
- Minimizers above the index cutoff give no seeds
- open: sort order of the seeds for chaining
- open: upper limit of seeds per read

## Sources
- Group Project Topics, BIOINF4103 (Huson), Topic 3
- Li, H. (2018). Minimap2: pairwise alignment for nucleotide sequences. *Bioinformatics* 34(18), 3094-3100.

> Method details: see Javadoc in `SeedLookup.java`