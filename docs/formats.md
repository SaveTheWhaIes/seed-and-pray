# Formats and conventions

Shared formats and convetions across the nine parts.

## Data flow

```mermaid
flowchart TD
    REF[("ref.fa")] --> FA["part 1: FastaReader"]
    FA -->|"Sequence list, ASCII bases"| MIN1["part 2: Minimizers"]
    MIN1 -->|"minimizer, pos, strand"| IDX["part 3: Index"]
    FA -->|"reference bases"| IDX
    IDX --> SPI[("ref.spi")]

    FQ[("reads.fq")] --> FQR["part 1: FastqReader"]
    FQR -->|"Read, one at a time"| MIN2["part 2: Minimizers"]
    MIN2 -->|"read minimizers, both strands"| SEED["part 4: Seed lookup"]
    SPI -->|"minimizer to occurrences"| SEED
    SEED -->|"read offset, genome pos, strand"| CAND["part 5: Candidate selection"]
    CAND -->|"strand, diagonal, genome window"| EXT["part 6: Extension"]
    SPI -->|"reference bases"| EXT
    EXT -->|"score, 0-based pos, CIGAR"| MQ["part 7: Mapping quality"]
    MQ -->|"Alignment"| SW["part 1: SamWriter"]
    SW --> OUT[("out.sam")]
```

`part 8` wraps the two paths as the `index` and `map` subcommands. `part 9`
is our own extension and is not yet chosen.

## Input and output per part

| # | Part | In | Out |
|---|---|---|---|
| 1 | FASTA input | `Path` to a `.fa` | `List<Sequence>`, bases upper case ASCII, only ACGTN |
| 1 | FASTQ input | `Path` to a `.fq` | one `Read` per record, streamed, bases ASCII, qualities raw Phred+33 |
| 1 | SAM output | the references, then one `Alignment` per record | SAM text: header, then eleven tab separated fields per line |
| 2 | Minimizers | `byte[]` ASCII bases, plus k and w | per window the smallest hash: `(long minimizer, int pos, byte strand)`, pos 0-based |
| 3 | Index build | `List<Sequence>` plus k, w, maxOcc | the index file, see below: minimizer to occurrence list, plus the reference bases |
| 3 | Index load | `Path` to a `.spi` | the hash table in memory and the reference bases |
| 4 | Seed lookup | one `Read` and the loaded index | `(int readOffset, int genomePos, byte strand)` triples, for the read and its reverse complement |
| 5 | Candidate selection | the seed triples of one read | candidate loci: `(ref, strand, diagonal, genome window, seed count)`, best supported first |
| 6 | Extension | a candidate locus, the read bases, the reference bases | alignment score, 0-based start, CIGAR string |
| 7 | Mapping quality | best and second best alignment score | MAPQ 0 to 60, or 255 when unavailable |
| 8 | Command line | `argv` | dispatch to `index` or `map`, and the SAM stream for `map` |
| 9 | Our extension | open | open |

The diagonal in part 5 is genome position minus read offset, with a
tolerance for indels.

## Sequence in memory

A base is one ASCII byte, upper case. Sequence is `byte[]`, so a genome window is an offset and a length.

The FASTA and FASTQ readers normalise on the way in, which is
`Bases.fold(byte)`:

- Lower case is folded to upper case. Lower case in a FASTA is soft
  masking, an annotation and not different sequence. Case surviving into
  the k-mer encoding would make the same k-mer hash differently inside and
  outside masked regions, a silent recall loss in exactly the repeat
  regions where mapping is hardest.
- IUPAC ambiguity codes other than N, meaning R, Y, S, W, K, M, B, D, H
  and V, are folded to N.
- U is rejected rather than folded to T. This is a deliberate difference
  from minimap2, which accepts it: we map DNA against DNA, and an RNA
  FASTA arriving here is a mistake worth an error message. One table entry
  to change if that turns out to be wrong.
- Anything else is an error, never a silent N.

After the readers, only A, C, G, T and N exist anywhere in the tool.

## Numeric codes

`Bases.code(byte)` maps A, C, G, T to 0, 1, 2, 3 and everything ambiguous
to 4.

Codes are internal to part 2 and never appear in a signature between
parts. No part stores a sequence as codes. One table in one place, so no
second table can disagree with this one about N.

minimap2 does the same: `mm_sketch` takes ASCII and translates per base in
the hashing loop, and the code is a local that is never stored. BWA
converts while parsing and stores codes, which follows from its backward
search indexing by 0 to 3, and it pays for that by decoding back to
letters when it writes SAM.

## Coordinates

Everything inside the tool is 0-based. SAM POS is 1-based. The conversion
happens at that one boundary, in the caller of `SamWriter.write`, and is
named in the Javadoc of `Alignment.pos`.

## SAM output

Header: `@HD VN:1.6 SO:unsorted`, one `@SQ SN: LN:` per reference, and
`@PG ID:seed-and-pray PN:seed-and-pray VN:`.

Eleven mandatory fields, tab separated. FLAG 4 unmapped, 16 reverse
strand. CIGAR `*` when there is none. MAPQ 0 to 60, 255 meaning
unavailable, which is what the end-to-end spike emits before part 7
exists. SEQ is the reference-forward sequence, so a reverse strand hit
stores the reverse complement of the read and QUAL is reversed with it.

Checked by `scripts/check-sam.sh` with `samtools view` and
`samtools flagstat`. A warning from `samtools view` is a defect, usually a
missing `@SQ` or a length disagreeing with the header. The GitHub runner
has no samtools, so CI runs `./gradlew test` only and this check stays
local, before opening a pull request.

## The index file

`map` takes the index and the reads, and no FASTA: the index carries the
reference bases, so an index can never be paired with the wrong reference.
It also makes the index size the study measures the size of everything the
tool needs.

Bases are stored as plain ASCII, not packed. Packing is a later
optimisation whose effect on index size and speed is measurable, and a
candidate for part 9.

Big-endian, written with `DataOutputStream` and read with
`DataInputStream`.

| Field | Type | Note |
|---|---|---|
| magic | 4 bytes | `SPIX` |
| version | int | 1 |
| k | int | default 15 |
| w | int | default 10 |
| maxOcc | int | occurrence cutoff |
| dropped | int | minimizers dropped by the cutoff, which the topic sheet asks to be recorded |
| nRefs | int | |
| per ref: nameLen | int | |
| per ref: name | UTF-8 bytes | |
| per ref: basesLen | int | |
| per ref: bases | ASCII bytes | |
| nEntries | int | distinct minimizers kept |
| per entry: minimizer | long | |
| per entry: nOcc | int | |
| per occurrence: pos | int | 0-based, start of the k-mer |
| per occurrence: strand | byte | 0 forward, 1 reverse |

Part 3 owns the implementation and may adjust the detail, but the layout
is a contract with parts 4 and 6, so changes get announced.