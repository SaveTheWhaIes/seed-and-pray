# Benchmark

## Software versions

| Tool | Version | Source |
|---|---|---|
| minimap2 | 2.31-r1302 | bioconda |
| BWA | 0.7.19-r1273 | bioconda |
| Bowtie 2 | 2.5.5 | bioconda |
| samtools | 1.25 | bioconda |
| OpenJDK | 21.0.13 | conda-forge |
| Mason | 2.0.13 | bioconda |

Environment: `env/benchmark.yml`, exact versions in `env/benchmark.lock.yml`.
Creation: `conda env create -f env/benchmark.yml` (Linux or WSL).


## Read simulator
The task sheet specifies reads of 100 and 150 bp with error rates of 0.5 %, 2 % and 5 %, with and without indels, and a known true origin for every read. To reach this, Mason was chosen as a read simulator (mason_simulator 2.0.13), because it fulfils all of these requirements since each of them can be set separately: 

| Requirement | Mason option |
|---|---|
| Read length (100 / 150 bp) | `--illumina-read-length` |
| Error rate (0.5 / 2 / 5 %) | `--illumina-prob-mismatch` |
| With and without indels | `--illumina-prob-insert`, `--illumina-prob-deletion` (per-base probabilities; both default to 0.00005, so set them to 0 for the data sets without indels) |
| Number of reads (10⁵ to 10⁶) | `-n, --num-fragments` |
| Reproducibility | `--seed` |
| Known true position and strand | `-oa, --out-alignment` |

Option names are taken from the help text of `mason_simulator` 2.0.13
(`mason_simulator --help`).

Furthermore, Mason writes the complete true alignment of every read to a separate SAM file (Milhaven & Pfeifer 2023). This makes the evaluation step easier, because one can compare the two SAM files directly.

In contrast to that wgsim writes no separate ground truth file, it encodes the true origin of each read in the read name, this would make the evaluation more complex (wgsim README; Milhaven & Pfeifer 2023). In addition, wgsim does not generate indel sequencing errors, but only indel polymorphisms. It inserts indels into a copy of the reference genome and cuts the reads from the copy. As a consequence the reads that cover the same position contain the same indel. Furthermore, there is no relation between the error rate and the indels (parametrized separately), so the number of indels does not grow with the error rate (wgsim README). 

ART as the third proposed tool has the disadvantage that it cannot set the substitution error rate directly, but can only be changed indirectly by shifting the quality scores, that can make it less precise and more difficult to retrace (Huang et al. 2012; Milhaven & Pfeifer 2023, Table 1). Furthermore, with default settings ART makes fewer indels than expected (Milhaven & Pfeifer 2023).  

Overall, Mason was chosen for simulating the reads, because it is the only one of the three simulators that fulfils all requirements of the task sheet. Its disadvantages are that it makes too many indels with default settings (we set all error rates ourselves), and that erroneous bases have high quality scores. The second aspect may slightly affect tools that use base qualities when scoring alignments, such as Bowtie 2 (Milhaven & Pfeifer 2023). 


## Small Test 

Before simulating all data sets, a small test run with 1000 reads from E. coli was done to check that the tools work, that the output files look as expected and that the results make sense. The reads were 150 bp long and had a 2% error rate with indels (0.016 mismatches, 0.002 insertions and 0.002 deletions). We simulated the reads with Mason and mapped them with `minimap2 -ax sr`. Run with `bash scripts/small_test.sh`.

Results: 
- 999 of 1,000 reads were mapped
- Mason writes MAPQ 255 in the truth file meaning "not available" (SAM specification, Section 1.4); only the MAPQ of the mappers is used 
- The read names are identical in Mason's truth SAM and in the mapper's SAM (we only looked at first three reads). Therefore the evaluator can match the reads by their name.
- Soft-clipping can be noticed by the label S in the CIGAR column (SAM specification, Section 1.4). For soft clipping at the start of a read, the evaluator should correct POS considering the length of the soft clip.


## Simulated data sets 
All data sets were simulated with Mason (mason_simulator 2.0.13) from the E. coli reference (`data/ref/ecoli.fa`). Run with `bash scripts/simulate_all.sh` (default 10^5 reads per data set; for a quick test: `bash scripts/simulate_all.sh 1000`). 

The following 12 data sets were simulated: 2 read lengths (100 and 150 bp) × 3 error rates (0.5 %, 2 % and 5 %) × with and without indels. All reads are single-end. To maintain reproducibility we use the same seed (`--seed 1`) for all data sets.

| Error rate | Indels | Substitution | Insertion | Deletion |
|---|---|---|---|---|
| 0.5 % | no | 0.005 | 0 | 0 |
| 0.5 % | yes | 0.004 | 0.0005 | 0.0005 |
| 2 % | no | 0.02 | 0 | 0 |
| 2 % | yes | 0.016 | 0.002 | 0.002 |
| 5 % | no | 0.05 | 0 | 0 |
| 5 % | yes | 0.04 | 0.005 | 0.005 |

All values are probabilities per base. 

For the data sets without indels, insertion and deletion are set to 0, because Mason uses 0.00005 by default.

We decided to split the error rate into 80 % substitutions, 10 % insertions and 10 % deletions. Real Illumina reads have mostly substitution errors #TODO SOURCE, so the read simulation uses higher probabilities for indels than in real data. This is done to analyse the effect of indels on the mappers. The total error rate is the same with and without indels. 

Output files are stored in `data/simulation/` (not in the repository):
- `reads_<NAME>.fq` contains the simulated reads
- `truth_<NAME>.sam` contains the true alignment of every read 


## Evaluator 
