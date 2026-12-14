# `Read`

> **Goal:** Carry one sequencing read, its name, bases and qualities, from the FASTQ reader to the mapper and on into the SAM output.

## Context
- **Package:** `seedandpray`
- **Pipeline stage:** **Parse** → Minimize → Index → Seed → Chain → Extend → MAPQ → CLI
- **Upstream:** `FastqReader` · **Downstream:** the seed lookup and `Alignment` once the read has been placed

## Input → Output
- **In:** a name, a `byte[]` of ASCII bases and a `byte[]` of raw Phred+33 qualities
- **Out:** an immutable record, with `length()` as a convenience

## Workflow
1. The reader builds a fresh one per FASTQ record, so the consumer may keep it
2. The compact constructor rejects bases and qualities of different length
3. Parts 4 to 7 read the bases; part 7 and the writer carry the qualities through unchanged

## Usage
```java
FastqReader.forEach(path, read -> {
    int n = read.length();
    // seed, chain, extend
});
```

## Notes
- The name excludes the leading `@` and anything after the first space, so it matches what SAM QNAME expects

> Method details: see Javadoc in `Read.java`