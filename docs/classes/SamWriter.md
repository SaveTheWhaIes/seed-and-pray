# `SamWriter`

> **Goal:** Write a valid SAM file that `samtools` reads without complaint, so the evaluation scripts can treat our output exactly like a competitor's.

## Context
- **Package:** `seedandpray`
- **Pipeline stage:** Parse → Minimize → Index → Seed → Chain → Extend → MAPQ → **CLI**
- **Upstream:** `Alignment`, from parts 5 to 7 · **Downstream:** `samtools view`, `samtools flagstat`, and the benchmark scripts

## Input → Output
- **In:** the references for the header, then one `Alignment` per record
- **Out:** SAM text on the given `Writer`: `@HD VN:1.6 SO:unsorted`, one `@SQ SN: LN:` per reference, `@PG`, then eleven tab separated fields per record

## Workflow
1. The constructor writes the whole header at once, from the references it is given
2. `write` emits one record per `Alignment`
3. `close` flushes and releases the underlying writer

## Usage
```java
try (SamWriter out = new SamWriter(Files.newBufferedWriter(sam), refs)) {
    out.write(aln);
}
```

## Notes
- the `@SQ` lengths come from the same `Sequence` objects the records refer to and cannot drift from them
- Will be verified by `scripts/check-sam.sh` -> `samtools view` to prove it parses, then `samtools flagstat` against the counts planted in the toy fixture

> Method details: see Javadoc in `SamWriter.java`