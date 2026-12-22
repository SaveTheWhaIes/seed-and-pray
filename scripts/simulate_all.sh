#!/usr/bin/env bash
# Simulate reads with known origin with mason for the lengths 100 and 150 bases, with error rates of 0.5 %, 2 % and 5 %, with and without indels.
# Run from the repository root: bash scripts/simulate_all.sh [N] (N = number of reads, default 100000)

set -euo pipefail

REF=data/ref/ecoli.fa
OUT=data/simulation
N="${1:-100000}"

mkdir -p "$OUT"

# 12 simulated data sets: 2 read lengths (100 and 150 bp) × 3 error rates (0.5 %, 2 % and 5 %) × with and without indels
# the error rates are split into, 80 % mismatches, 10 % insertions and 10 % deletions

COMBINATIONS=(
    # NAME            LEN  SUB    INS     DEL
    "100_0.5_noindel  100  0.005  0       0"
    "100_0.5_indel    100  0.004  0.0005  0.0005"
    "100_2_noindel    100  0.02   0       0"
    "100_2_indel      100  0.016  0.002   0.002"
    "100_5_noindel    100  0.05   0       0"
    "100_5_indel      100  0.04   0.005   0.005"
    "150_0.5_noindel  150  0.005  0       0"
    "150_0.5_indel    150  0.004  0.0005  0.0005"
    "150_2_noindel    150  0.02   0       0"
    "150_2_indel      150  0.016  0.002   0.002"
    "150_5_noindel    150  0.05   0       0"
    "150_5_indel      150  0.04   0.005   0.005"
)


for combos in "${COMBINATIONS[@]}"; do

    read -r NAME LEN SUB INS DEL <<< "$combos"

    echo "Simulating $NAME"
    
    mason_simulator -ir "$REF" -n "$N" --seed 1 \
  --illumina-read-length "$LEN" \
  --illumina-prob-mismatch "$SUB" \
  --illumina-prob-insert "$INS" \
  --illumina-prob-deletion "$DEL" \
  -o "$OUT/reads_$NAME.fq" -oa "$OUT/truth_$NAME.sam"

done 