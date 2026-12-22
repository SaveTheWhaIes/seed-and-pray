# AI use

| Date | Who | Assistant | What for | What had to be corrected |
|---|---|---|---|---|
| 2026-12-11 | Laurens | Claude Opus | Wrapper and test suite setup | Setup order was wrong |
| 2026-12-11 | Hanna | Claude Opus | Help for creating env/benchmark.lock.yml | I asked how to save the exact versions of all installed packages of my environment (needed for reproducibility) |
| 2026-12-14 | Laurens | Claude Opus | Debugging + Documentation | Spelling and formatting |
| 2026-12-16 | Pia | Claude Opus | Supporting tool for research, overview and drafting docs (parts 2-4) | Adapted to blueprint and spec |
| 2026-12-17 | Hanna | Claude Opus | Wrotes the download() function in scripts/get_data.sh (downloads a genome from NCBI by accession, extracts the FASTA, prints contigs and length) | - |
| 2026-12-21 | Hanna | Claude Opus | Refined the minimap2 command | changed command from `-a -sr` to `-ax sr`(`sr` is a preset that needs the option `-x`)|
| 2026-12-21 | Hanna | Claude Opus | Correction of cripts/small_test.sh | Note that script should start with `#!/usr/bin/env bash` and helped with the output paths of the script | 
| 2026-12-22 | Hanna | Claude Opus | Correction of scripts/simulate_all.sh | Correct that variables in the mason_simulator call need a `$`(e.g. `"$LEN"`), otherwise Mason gets the text "LEN" instead of the value|
| 2026-12-22 | Hanna | Claude Opus | Correction of scripts/simulate_all.sh | Correct that the output file names must contain the name of the data set (`${NAME}´), otherwise every run overwrites the same two files|
