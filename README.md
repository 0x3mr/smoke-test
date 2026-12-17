# Clinic Appointment Management System

Everyone works directly on `main`. Each person has two deliverables.

1. Push your own code and assigned evidence to `main`.
2. Enter your findings in your sections of the shared private Word document.

Use JDK 17, Maven 3.9.x and Bash or Git Bash. Clone once and run commands from the repository root.

```sh
git clone https://github.com/0x3mr/smoke-test.git
cd smoke-test
git switch main
git pull --ff-only origin main
```

| Area | Files you own under src/test/java/clinic | Other files you own | Word sections |
|---|---|---|---|
| Booking | BookingTest.java | evidence/surefire and evidence/jacoco | Setup, 2.1 lists and booking, 2.3, 3, 6 |
| Changes | ChangesTest.java and RepositoryInteractionTest.java | — | 2.1 cancellation and rescheduling, 2.2 |
| Lifecycle | LifecycleTest.java and MutationRegressionTest.java | evidence/pit-baseline and evidence/pit-final | 2.1 confirmation through completion, 4 |
| Console | ConsoleTest.java | performance/Clinic.jmx and evidence/jmeter | 5 |

Use the existing ClinicFixture. Leave shared files, production source and the POM unchanged. Keep the Word file and student details private. The team guide has the exact commands per person.

## Push your own files

Run your tests first. Stage only the paths you own. Example for the changes area.

```sh
git add src/test/java/clinic/ChangesTest.java src/test/java/clinic/RepositoryInteractionTest.java
git commit -m "Test appointment changes and repository interactions"
git pull --rebase origin main
git push origin main
```

If someone pushes first, repeat the last two commands. Never force push. If a rebase conflicts, use `git rebase --abort` and check the affected file with its owner.

## Timing in Cairo

- **18 December, 2 PM** — Push the first working tests. Console performance work can run independently.
- **18 December, 8 PM** — Lifecycle finishes [PIT](evidence/README.md) and pushes any additional tests. Test code is then final.
- **19 December, noon** — Booking publishes final counts and coverage. Everyone finishes their own Word entries. The course deadline is 11:59 PM.

Use [the evidence commands](evidence/README.md) and [JMeter instructions](performance/README.md). Only contact someone if a blocker affects their files or a deadline.
