# `candidate-selector`

> **Goal:** Select possible read-mapping locations from seed hits

## Context
- **Package:** seedandpray
- **Pipeline stage:**  Seed lookup -> Candidate selection -> Alignment
- **Upstream:** Pias's seed lookup
- **Downstream:** Alignment 

## Input → Output
- **In:**  `List<SeedHit>`, containing contig ID, reference offset, oriented read offset and strand
- **Out:** `List<Candidate>` containing contig ID, strand, estimated read start and support count
- All offsets are 0-based!

## Workflow
1. Calculate estimatedStart = referenceOffset - orientedReadOffset.
2. Search existing candidates for the same contig, strand and start
3. If found, increase support by one
4. Otherwise, create a candidate with support 1.

## Supporting classes
- SeedHit stores one seed match
- Candidate stores one possible mapping location.

## Tests
- Empty input produces no candidates.
- One hit produces one candidate with support 1.
- Two different hits supporting the same start produce one candidate with support 2.



## Notes
- not connected 
- dupplicates are not taken care of yet
