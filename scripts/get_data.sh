#!/usr/bin/env bash
# Downloads the reference genomes into data/ref/
# Run from the repository root: bash scripts/get_data.sh
# Requires: ncbi-datasets-cli (see env/benchmark.yml) and unzip
set -euo pipefail                      

OUT=data/ref
mkdir -p "$OUT"

download() {                           # $1 = NCBI-Accession, $2 = Dateiname
  local acc=$1 name=$2
  if [[ -s "$OUT/$name.fa" ]]; then echo "$name: schon vorhanden"; return; fi
  datasets download genome accession "$acc" --include genome --filename "$OUT/$name.zip"
  unzip -o -q "$OUT/$name.zip" -d "$OUT/$name.tmp"
  cat "$OUT/$name.tmp"/ncbi_dataset/data/"$acc"/*.fna > "$OUT/$name.fa"
  rm -r "$OUT/$name.zip" "$OUT/$name.tmp"
  echo "$name: $(grep -c '>' "$OUT/$name.fa") Contigs, $(grep -v '>' "$OUT/$name.fa" | tr -d '\n' | wc -c) bp"
}

# Main data sets: 
download GCF_000005845.2 ecoli         # E. coli K-12 MG1655
download GCF_000146045.2 yeast         # S. cerevisiae S288C (R64)

# Bacteria of different sizes for index-scaling 
download GCF_000027325.1 mgen          # Mycoplasma genitalium G37
download GCF_000013425.1 saur          # Staphylococcus aureus NCTC 8325
download GCF_000006765.1 paer          # Pseudomonas aeruginosa PAO1
download GCF_000203835.1 scoe          # Streptomyces coelicolor A3(2)
