# Test Report — Mini Loan Origination (Swing delivery)

## Environment used for this verification

| Item | Value |
|---|---|
| OS | Windows 11 |
| JDK | Temurin OpenJDK 17.0.21.1+2 (portable, `%TEMP%\lombokenv`) |
| Maven | Apache Maven 3.9.9 (portable) |
| MySQL | MySQL Community Server 26.10 installed and running |
| App DB | `lending_db` schema present; seed data optional |
| Test DB | `lending_test_db` created automatically by the integration tests |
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
| Compile main + test sources | BUILD SUCCESS | `mvn clean package` completed; `target/mini-loan-origination.jar` produced | PASS |
| Unit tests (EMI, FOIR, eligibility, validation, dates, CSV, scheduler maths) | All pass | `Tests run: 50, Failures: 0, Errors: 0, Skipped: 0` | PASS |
| MySQL integration tests | Run against `lending_test_db` | `Tests run: 33, Failures: 0, Errors: 0, Skipped: 0` — workflow, disbursement, reports and utilities all executed against real MySQL | PASS |
| Total suite | All tests pass | `Tests run: 83, Failures: 0, Errors: 0, Skipped: 0` | PASS |
| Jar launch without MySQL | Clear startup error and non-zero exit | Exit code 1; printed "Cannot use the database ... Check that MySQL is running ..." | PASS |
| `lending_db` connectivity | App DB reachable with configured credentials | Schema tables present; `customers`/`loan_applications` currently 0 rows until `sql\seed.sql` is run | PASS |
| Swing UI end-to-end (all screens, workflow, utilities, reports) | Functional desktop app | Not interactively executed in this session; requires a display session and manual clicking | NOT VERIFIED |
| UI screenshots | Capture each screen | Not captured yet | NOT VERIFIED |

## What the integration tests covered

`LoanWorkflowIntegrationTest` (13), `DisbursementIntegrationTest` (7), `ReportIntegrationTest` (7) and
`UtilityIntegrationTest` (6) ran against a real MySQL `lending_test_db`. They verify customer creation
and search, draft/edit rules, eligibility auto-reject, reviewer and credit-approval transitions,
rejection reasons, one-time disbursement, duplicate reference rejection, controlled rollback,
all six reports, overdue alerts without duplicates, CSV export and CoreDataPush → EXIT.

## Issue found and fixed during verification

`application-local.properties` was overriding the test `db.url`, so integration tests tried to reset
the real `lending_db` and failed with "Refusing to reset non-test database". `DatabaseTestSupport`
now pins `db.url` to `lending_test_db`, so tests can never touch the application database.

## Still to do on a machine with a display

1. Run `java -jar target\mini-loan-origination.jar` with MySQL running.
2. Exercise every Swing screen and capture screenshots for the submission package.
3. Optionally load `sql\seed.sql` into `lending_db` for demo data.
