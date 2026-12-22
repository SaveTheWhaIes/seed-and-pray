#!/usr/bin/env bash
# Small test: 1,000 E. coli reads (150 bp, 2 % errors with indels, seed 1),
# simulated with Mason and mapped with minimap2.
# Run from the repository root: bash scripts/small_test.sh

set -euo pipefail

REF=data/ref/ecoli.fa
OUT=data/simulation/small_test

mkdir -p "$OUT"

mason_simulator -ir "$REF" -n 1000 --seed 1 \
  --illumina-read-length 150 \
  --illumina-prob-mismatch 0.016 \
  --illumina-prob-insert 0.002 \
  --illumina-prob-deletion 0.002 \
  -o "$OUT/reads_test1000.fq" -oa "$OUT/truth_test1000.sam"


minimap2 -ax sr "$REF" "$OUT/reads_test1000.fq" > "$OUT/mm2_test1000.sam" # output as sam format, short reads (k=21, w=11)
samtools flagstat "$OUT/mm2_test1000.sam"

echo "Truth (first 3 reads):"
samtools view "$OUT/truth_test1000.sam" | head -3 | cut -f1-6

echo "minimap2 (first 3 reads):"
samtools view "$OUT/mm2_test1000.sam" | head -3 | cut -f1-6

