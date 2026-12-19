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
2. Sort a copy of the hits by estimated start.
3. Ignore exact duplicate hits.
4. Group hits with the same contig and strand within the configured tolerance.
5. Keep the smallest start as the group anchor and count supporting hits.
6. Return candidates ordered by support, highest first.
7. Calculate reference windows with padding and clip them to contig boundaries.

## Supporting classes
- SeedHit stores one seed match.
- Candidate stores a possible mapping location and its support.
- ReferenceWindow stores a 0-based interval: start included, end excluded.

## Tests
- Empty input and single hits.
- Grouping and separation by contig, strand and estimated start.
- Duplicate handling and support ranking.
- Tolerance boundaries, reversed input and prevention of chained merging.
- Reference-window calculation, clipping and invalid arguments.
- Candidate selection followed by reference-window calculation.
- These tests passed locally.

## Notes
- Default tolerance is zero; negative tolerance is rejected.
- Group anchors remain fixed so groups cannot grow beyond tolerance.
- Input-list order is preserved.
- Equal-support ordering is unspecified.
- Seed lookup and alignment are not connected yet.
- Alignment currently has a stub and an intentionally failing test.
