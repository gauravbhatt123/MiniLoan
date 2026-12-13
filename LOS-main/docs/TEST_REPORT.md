# Test Report — Mini Loan Origination (Swing delivery)

## Environment used for this verification

| Item | Value |
|---|---|
| OS | Windows 11 |
| JDK | Temurin OpenJDK 17.0.21.1+2 (portable, `%TEMP%\lombokenv`) |
| Maven | Apache Maven 3.9.9 (portable) |
| MySQL | **Not installed / not reachable** in this environment |
| Project | `C:\Users\bhatt\Downloads\LOS-main\LOS-main` |

## Commands executed

```bat
mvn clean package
mvn test
java -Djava.awt.headless=true -jar target\mini-loan-origination.jar
```

## Results

| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| Compile main + test sources | BUILD SUCCESS | `mvn clean package` completed; `target/mini-loan-origination.jar` produced (4.5 MB) | PASS |
| Unit tests (EMI, FOIR, eligibility, validation, dates, CSV, scheduler maths) | All pass | `Tests run: 50, Failures: 0, Errors: 0, Skipped: 0` | PASS |
| MySQL integration tests | Run against `lending_test_db` | Skipped: "database not available: Communications link failure" | NOT VERIFIED |
| Jar launch without MySQL | Clear startup error and non-zero exit | Exit code 1; printed "Cannot use the database at jdbc:mysql://localhost:3306/lending_db ... Check that MySQL is running ..." | PASS |
| Swing UI end-to-end (all screens, workflow, utilities, reports) | Functional desktop app | Not executed: requires MySQL and a display session | NOT VERIFIED |
| Database-backed assignment scenarios (disbursement, rollback, alerts, CoreDataPush, reports, persistence) | Verified per `docs/test-cases.md` | Not re-executed here because MySQL is unavailable | NOT VERIFIED |

## Evidence notes

* `docs/test-cases.md` contains the detailed scenario catalogue and prior executed evidence for the
  backend (83 tests on a Mac/MySQL environment). Those results are **not** claimed as re-run here.
* `docs/REQUIREMENT_TRACEABILITY.md` marks every assignment requirement with the same PASS /
  NOT VERIFIED distinction.

## What still needs a MySQL-backed run

1. `mvn test` with MySQL running → integration suite should execute (not skip).
2. `java -jar target\mini-loan-origination.jar` with `sql\schema.sql`/`seed.sql` loaded → exercise all
   Swing screens, workflow transitions, utilities and reports.
3. Capture UI screenshots for the final submission package.

## Honest limitation

This environment had no JDK, Maven or MySQL initially. A portable JDK 17 and Maven 3.9.9 were downloaded
to `%TEMP%` for verification. MySQL could not be installed/started here, so all database-dependent
verification remains pending and is documented as NOT VERIFIED rather than fabricated.
