# `FastqReader`

> **Goal:** Stream a read file as `Read` records, one at a time, so that a million reads are never computed at once.

## Context
- **Package:** `seedandpray`
- **Pipeline stage:** **Parse** → Minimize → Index → Seed → Chain → Extend → MAPQ → CLI
- **Upstream:** a `.fq` file given on the command line · **Downstream:** the seed lookup of part 4, through the consumer the caller supplies

## Input → Output
- **In:** `Path` to a FASTQ file, four lines per record
- **Out:** nothing returned; one `Read` handed to the `Consumer<Read>` per record, bases upper case ASCII, qualities the raw Phred+33 bytes

## Workflow
1. Reads four lines at a time, holding one record
2. Takes the name from the `@` line, without the `@` and without any comment after the first space
3. Normalises the bases through `Bases.fold` and passes the quality bytes through untouched
4. Builds a fresh `Read`, so the consumer may keep the one it is given
5. Throws on a record that is not four lines, on a `+` line that neither is bare nor repeats the name, and on bases and qualities of different length

## Usage
```java
FastqReader.forEach(Path.of("data/reads.fq"), read -> {
    // map one read
});
```

## Notes
- a quality string may contain `@` and the `+` line may repeat the identifier -> splitting the file on `@` looks right on a toy file and corrupts real data

> Method details: see Javadoc in `FastqReader.java`