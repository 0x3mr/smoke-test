# Clinic Appointment Management System

The supplied Java console project is at the repository root. The production source and Maven configuration are unchanged. The test classes are starting points. No graded tests or performance measurements are included.

## Start here

Use JDK 17 and Maven 3.9.x. Run these commands from the project root after cloning. Replace the branch name with the one in your row.

```sh
git switch main
git pull --ff-only
git switch -c test/booking
java -version
mvn -version
mvn clean test
java -cp target/classes clinic.Main
```

The baseline has zero test methods. Check the executed count after adding tests. Use `mvn -Dtest=BookingTest test` to run one class.

| Branch | Files under src/test/java/clinic | Work |
|---|---|---|
| test/booking | BookingTest | R1–6, doctor list and patient history, integration |
| test/changes | ChangesTest, RepositoryInteractionTest | R7–11, repository mocking and verification |
| test/lifecycle | LifecycleTest | R12–15, PIT baseline and retest |
| test/console | ConsoleTest, performance/Clinic.jmx | Console, JaCoCo and JMeter |

Use the private team guide for assignments. Open a pull request with the scenario IDs, command, results and any defects. Keep student information and the submission report outside this public repository.

## Evidence

After merging the first suite, run `mvn clean test` and then `mvn org.pitest:pitest-maven:mutationCoverage`. Archive the baseline before improving assertions. Repeat on the final revision. See [evidence instructions](evidence/README.md) and the [JMeter starter](performance/README.md).
