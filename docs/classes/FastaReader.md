# `FastaReader`

> **Goal:** Read a reference FASTA into `Sequence` records with the bases normalised, so no later part has to care about case or ambiguity codes.

## Context
- **Package:** `seedandpray`
- **Pipeline stage:** **Parse** → Minimize → Index → Seed → Chain → Extend → MAPQ → CLI
- **Upstream:** a reference `.fa` file given on the command line · **Downstream:** the minimizer sketch and the index

## Input → Output
- **In:** `Path` to a FASTA file, records of any length, sequences split over any number of lines
- **Out:** `List<Sequence>`, bases upper case ASCII containing only A, C, G, T, N

## Workflow
1. Reads the file whole, as the index is built from the reference in one pass
2. Takes the record name as the first word of each header line, without the `>`
3. Concatenates the sequence lines of a record
4. Normalises every base through `Bases.fold`
5. Throws on a first non-blank line that is not a header, on a header with no sequence, and on a byte that is not a nucleotide

## Usage
```java
List<Sequence> refs = FastaReader.readAll(Path.of("data/ecoli.fa"));
```

## Notes
- the body throws `UnsupportedOperationException` -> parts 2 and 3 can be written and tested against it now

> Method details: see Javadoc in `FastaReader.java`