# Clinic Appointment Management System

A Java console application for viewing doctors and managing patient appointments. The menu supports booking, confirmation, rescheduling, cancellation, check-in and completion.

The application stores appointments in memory. Each session starts with a predefined list of doctors and an empty appointment history.

**Status** — In development. The console application runs locally. Automated tests and the performance plan are in progress.

## Run locally

Install JDK 17 and Apache Maven 3.9.x. Check that `mvn -version` shows Java 17.

```sh
git clone https://github.com/0x3mr/smoke-test.git
cd smoke-test
mvn clean compile
java -cp target/classes clinic.Main
```

Choose `1` to list doctors or `2` to book an appointment. Enter a future date and time in `yyyy-MM-ddTHH:mm` format. Choose `0` to exit.

## Development

Open `pom.xml` as a Maven project in your IDE. The application entry point is `clinic.Main`.

- `src/main/java/clinic/` contains the models, in-memory repositories, appointment service and console interface.
- `src/test/java/clinic/` contains the JUnit and Mockito test setup.
- [performance/](performance/README.md) contains the Apache JMeter plan.

Run `mvn clean test` from the project root to execute available tests. See [test reports](evidence/README.md) for coverage and mutation testing commands.
