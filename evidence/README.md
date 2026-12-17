# Evidence

Run from the repository root in Bash or Git Bash. The helper copies reports into the assigned folders. Commit only your own paths. Keep raw Maven XML private because it can include local system properties.

| Owner | When | Command | Output in evidence/ |
|---|---|---|---|
| Lifecycle | After pulling the first suite | `bash collect.sh pit-baseline` | pit-baseline/ |
| Lifecycle | After improving tests locally | `bash collect.sh pit-final` | pit-final/ |
| Booking | After pulling the final tests | `bash collect.sh coverage` | surefire/ and jacoco/ |
| Console | Independently after implementing the sampler | `bash collect.sh jmeter` | jmeter/results.jtl and jmeter/dashboard/ |

Open index.html in each generated HTML folder. Use the Surefire text summaries for the counts. The helper refuses to overwrite previous output. For a deliberate rerun, move the relevant output folder outside the repository first. Keep the original PIT baseline.

If a test fails, Maven stops. Inspect the failure before collecting results. Document genuine defects in Word and keep the original behavior visible.
