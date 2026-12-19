# `MinimizerIndex`

> **Goal:** Store, for every minimizer hash of the reference, where it occurs, so that read minimizers can be looked up in constant time.

## Context
- **Package:** `seedandpray`
- **Pipeline stage:** Parse → Minimize → **Index** → Seed → Chain → Extend → MAPQ → CLI
- **Upstream:** `List<Sequence>` from `FastaReader`, minimizers from `MinimizerExtractor` (part 2) · **Downstream:** the seed lookup (part 4)

## Input → Output
- **In:** `List<Sequence>` (reference, FASTA), `int k` and `int w` (the same values used for the reads)
- **Out:** a `HashMap<Long, List<Hit>>` from minimizer hash to its occurrences, where `record Hit(int seqId, int pos, boolean reverse)` gives the reference sequence (index in the list), the position and the strand

## Workflow
1. Calls `MinimizerExtractor` on each reference sequence
2. Adds every minimizer as a `Hit` to the list under its hash
3. Counts how often each hash occurs
4. Drops or marks hashes above the cutoff (the most repetitive fraction) 

## Usage
```java
MinimizerIndex index = MinimizerIndex.build(refs, k, w);
List<Hit> hits = index.get(minimizer.hash());
```

## Notes
- k, w and the hash function must match those used for the reads, or no seeds are found
- open: cutoff as a fraction (minimap2 `-f 0.0002`) or as a fixed count
- open: `HashMap<Long, List<Hit>>` first; sorted `long[]` as in minimap2 if the benchmark shows the index is too slow or too large
- open: whether the index is saved to disk or rebuilt on every run

## Sources
- Group Project Topics, BIOINF4103 (Huson), Topic 3
- Li, H. (2016). Minimap and miniasm: fast mapping and de novo assembly for noisy long sequences. *Bioinformatics* 32(14), 2103-2110.
- Li, H. (2018). Minimap2: pairwise alignment for nucleotide sequences. *Bioinformatics* 34(18), 3094-3100.

> Method details: see Javadoc in `MinimizerIndex.java`