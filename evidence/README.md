# Local evidence folder

Copy whole report directories here before running Maven clean. Keep the original HTML assets and relative links. These outputs are ignored by Git. Collect them from the machine that ran the suite for the final submission archive.

| Source | Destination |
|---|---|
| target/surefire-reports | surefire/ |
| target/site/jacoco | jacoco/ |
| target/pit-reports directory containing index.html, first run | pit-baseline/ |
| Same directory after addressing survivors | pit-final/ |
| JMeter raw samples and HTML output | jmeter/results.jtl and jmeter/dashboard/ |

Record the commit, tool versions and workload for each run. Check each HTML index from the extracted archive. A GitHub source download alone omits these results.
