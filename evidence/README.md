# Test reports

Run these commands from the repository root using Bash or Git Bash.

| Command | Output under `evidence/` |
| --- | --- |
| `bash collect.sh coverage` | Surefire summaries in `surefire/` and JaCoCo coverage in `jacoco/` |
| `bash collect.sh pit-baseline` | Initial PIT report in `pit-baseline/` |
| `bash collect.sh pit-final` | Follow-up PIT report in `pit-final/` |
| `bash collect.sh jmeter` | Raw samples and dashboard in `jmeter/` |

Coverage and mutation reports require executable tests. The performance report requires a working [JMeter plan](../performance/README.md).

Open each report’s `index.html` in a browser. The script preserves existing output. Move the corresponding directory before repeating a run.
