# `Sequence`

> **Goal:** Carry one reference sequence, its name and its bases, between every part that touches the genome.

## Context
- **Package:** `seedandpray`
- **Pipeline stage:** **Parse** → Minimize → Index → Seed → Chain → Extend → MAPQ → CLI
- **Upstream:** `FastaReader` · **Downstream:** the index, the extension and `SamWriter` for the `@SQ` header lines

## Input → Output
- **In:** a name and a `byte[]` of ASCII bases, as the reader produces them
- **Out:** an immutable record, with `length()` as a convenience

## Workflow
1. The reader builds one per FASTA record
2. Everything downstream reads bases by index, or takes a window as an offset and a length, and never copies

## Usage
```java
Sequence ref = FastaReader.readAll(path).get(0);
byte base = ref.bases()[pos];
```

## Notes
- The record holds the array rather than copying it, so `equals` and `hashCode` are identity based
- similar shape as htsjdk's `ReferenceSequence(String name, int index, byte[] bases)`

> Method details: see Javadoc in `Sequence.java`