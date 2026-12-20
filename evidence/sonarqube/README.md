# SonarQube bonus evidence

## Environment

- Baseline: `9762c3d3260acf4b86f16794c4c8ea8ccd28760f`, confirmed as the submitted `origin/main` on 2026-12-21 (Egypt time).
- Branch: `bonus/sonarqube`.
- SonarQube Community Build: `26.12.0.136340`, MQR mode, embedded database.
- Docker image: `sonarqube:latest`, digest `sha256:823d10b1fb7b1524c9abd339f13caefbe52a5d1e26f5b3d436099b0aa7e941dc`.
- Maven scanner: `5.8.0.7211`, automatically provisioned Java `21.0.13.1` (Eclipse Adoptium).
- Application Java: `17.0.21.1` (Arch Linux), Maven `3.10.0`, JaCoCo `0.8.12`, PIT `1.17.3`.
- Project: **Clinic Appointment Management System**, key `clinic-appointment-sonarqube-bonus`.
- Java quality profile: built-in **Sonar way core**, 263 active rules in both analyses.
- Local server: <http://127.0.0.1:19000/summary/overall?id=clinic-appointment-sonarqube-bonus>.

## Reproduction

Start a dedicated instance if needed, using the recorded image digest:

```bash
docker run -d --name smoke-test-sonarqube \
  -e SONAR_ES_BOOTSTRAP_CHECKS_DISABLE=true \
  -p 127.0.0.1:19000:9000 \
  sonarqube@sha256:823d10b1fb7b1524c9abd339f13caefbe52a5d1e26f5b3d436099b0aa7e941dc
```

After `/api/system/status` reports `UP`, initialize the administrator, create the named project and generate an analysis token. Use the following commands on the baseline revision and again on the bonus revision, keeping the same server, project and default profiles. Set `SONAR_TOKEN` privately in the environment.

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
export SONAR_HOST_URL=http://127.0.0.1:19000
mvn clean verify
mvn org.pitest:pitest-maven:mutationCoverage
mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211:sonar \
  -Dsonar.projectKey=clinic-appointment-sonarqube-bonus \
  -Dsonar.projectName="Clinic Appointment Management System" \
  -Dsonar.maven.scanAll=false \
  -Dsonar.sources=src/main/java \
  -Dsonar.tests=src/test/java \
  -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
```

The scanner initially used the Maven artifact ID as the display name. The unmodified baseline was scanned again with the explicit project name before any source changes. The saved before and after analyses use the command above. Both compute engine tasks completed with `SUCCESS`.

Both stages imported the generated JaCoCo XML. The scanner indexed 17 Java files before and 16 after the fix (10 production files in both stages). Community Build analyzed the local bonus checkout using its dedicated project without a branch parameter.

## Reported issue and remediation

The baseline returned exactly one issue and zero security hotspots, so the following is the entire reported issue set.

| Rule | Baseline location | Reported message | Impact | Selected |
| --- | --- | --- | --- | --- |
| `java:S2187` | `src/test/java/clinic/MutationRegressionTest.java:4` | Add some tests to this class. | Maintainability, BLOCKER (code smell) | Yes |

The class was an empty placeholder reserved for regression tests if mutations survived. A test class with no executable tests can create a misleading impression of regression coverage and adds an unnecessary test-suite artifact. Baseline PIT killed all 62 mutations, and the class contained no tests or supporting logic. Deleting the five-line file removes the unused placeholder while preserving all 61 existing tests and application behavior. No rule, quality profile, coverage exclusion, build configuration or dependency was changed.

SonarQube issue key `ad1c2cc0-038f-4e13-9cd7-4df212001648` moved from `OPEN` to `FIXED` (legacy status `CLOSED`, resolution `FIXED`). Zero new issues appeared.

## Measured comparison

| Measure | Before | After |
| --- | ---: | ---: |
| Open SonarQube issues | 1 | 0 |
| Maintainability issues | 1 | 0 |
| Reliability issues | 0 | 0 |
| Security issues / hotspots | 0 / 0 | 0 / 0 |
| Quality gate | Passed | Passed |
| SonarQube coverage | 78.7% | 78.7% |
| Duplication density | 0.0% | 0.0% |
| JaCoCo line coverage | 75.60% (220/291) | 75.60% (220/291) |
| JaCoCo branch coverage | 85.29% (116/136) | 85.29% (116/136) |
| AppointmentService line coverage | 100% (116/116) | 100% (116/116) |
| AppointmentService branch coverage | 100% (86/86) | 100% (86/86) |
| JUnit tests passed | 61 | 61 |
| JUnit failures / errors / skipped | 0 / 0 / 0 | 0 / 0 / 0 |
| PIT mutations killed | 62/62 (100%) | 62/62 (100%) |

Both Maven builds and both PIT runs completed successfully. Test counts in both runs were BookingTest 10, ChangesTest 31, ConsoleTest 4, LifecycleTest 6 and RepositoryInteractionTest 10. SonarQube coverage combines line and condition coverage (336/427), whereas the JaCoCo percentages measure lines and branches individually.

The gate evaluates new code and passed in both saved analyses. The default Community Build analyzer reported only one issue, and the limited security analysis available in Community Build does not cover all vulnerability classes.

## Evidence files

| Stage | Overall Code screenshot | Issues screenshot | API measures and gate | API issues |
| --- | --- | --- | --- | --- |
| Before | [overview.png](before/overview.png) | [issues.png](before/issues.png) | [metrics.json](before/metrics.json) | [issues.json](before/issues.json) |
| After | [overview.png](after/overview.png) | [issues.png](after/issues.png) | [metrics.json](after/metrics.json) | [issues.json](after/issues.json) |

Screenshots were captured from the live browser UI following successful compute engine processing. The Issues pages show open issues. The API exports include fixed issues as well. The installed Web API documentation (`/web_api`, `/api/webservices/list`) was consulted and issue searches used pagination with a page size of 500. Measures, quality gate, profiles and compute engine task data are captured from `api/measures/component`, `api/qualitygates/project_status`, `api/qualityprofiles/search` and `api/ce/task`. The issue search used `api/issues/search` with all applicable statuses. The security hotspot search returned zero items in both stages.

Official references: [Community Build setup](https://docs.sonarsource.com/sonarqube-community-build/try-out-sonarqube), [Maven scanner](https://docs.sonarsource.com/sonarqube-community-build/analyzing-source-code/scanners/sonarscanner-for-maven), [Java coverage](https://docs.sonarsource.com/sonarqube-community-build/analyzing-source-code/test-coverage/java-test-coverage).
