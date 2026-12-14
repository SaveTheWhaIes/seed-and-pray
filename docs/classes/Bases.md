# `Bases`

> **Goal:** Normalise raw input bytes to ASCII ACGTN and provide the one numeric base encoding the whole tool shares.

## Context
- **Package:** `seedandpray`
- **Pipeline stage:** **Parse** → Minimize → Index → Seed → Chain → Extend → MAPQ → CLI
- **Upstream:** the raw bytes of a FASTA or FASTQ file · **Downstream:** `FastaReader`, `FastqReader` and the k-mer encoder

## Input → Output
- **In:** one raw byte from a sequence line, any case, possibly an IUPAC ambiguity code
- **Out:** `fold` gives one upper case byte out of A, C, G, T, N; `code` gives `int` 0 to 3 for A, C, G, T and 4 for anything ambiguous

## Workflow
1. Two static 256-entry tables are built once, indexed by the byte value
2. `fold` folds case and maps the ten IUPAC codes other than N to N, and throws on anything else, U included
3. `foldAll` applies `fold` over a whole array in place
4. `code` is used only by the k-mer encoder, never to store a sequence

## Usage
```java
byte[] bases = Bases.foldAll(line);   // "acgRt" -> "ACGNT"
int c = Bases.code(bases[i]);         // 0..3, or Bases.AMBIGUOUS
```

## Notes
- U is rejected rather than folded to T, unlike minimap2 -> can be changed later

> Method details: see Javadoc in `Bases.java`