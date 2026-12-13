# Mini Loan Origination Application

A Java desktop application that takes a customer from **loan application** to
**eligibility assessment**, **review**, **credit approval**, **simulated disbursement** and a
**core-banking push**. Built for the Newgen Java and SQL Campus Assignment.

The packaged jar opens a professional **Java Swing** interface. The original menu-driven console
entry point is still available for quick scripted demos.

```
DRAFT → UNDER_REVIEW → CREDIT_APPROVAL → APPROVED → DISBURSED → CORE_BANKING_PUSH → EXIT
              │                │              │
              └──── REJECTED ◄─┴──────────────┘   (eligibility failure, reviewer or credit officer)
```

## Technology

| Concern | Choice |
|---|---|
| Language | Java 17 |
| UI | Java Swing (`JFrame`, `CardLayout`, `JTable`, dialogs, `SwingWorker`) |
| Database | MySQL 8 |
| Data access | Plain JDBC (`DriverManager`, `PreparedStatement`, explicit transactions) |
| Build | Maven (single runnable jar via the shade plugin) |
| Tests | JUnit 5 |
| Money | `BigDecimal` everywhere; Indian digit grouping for display |
| Background jobs | `ScheduledExecutorService` |
| Files | Java NIO for the Application Form (.txt) and the pending-review CSV |

No frameworks (no Spring, Hibernate or Lombok). The only runtime dependency is MySQL Connector/J.

## Project structure

```
pom.xml
EXECUTION_GUIDE.md                  ← step-by-step Windows install + run instructions
application-local.properties.example   ← copy to application-local.properties for your password
sql/
  schema.sql      7 tables with PK / FK / UNIQUE / CHECK constraints
  seed.sql        fictional demo data covering every status
  reports.sql     the six report queries (the app loads and runs THIS file)
backend/src/main/java/com/lending/   backend only: model, dao, service, util
backend/src/main/resources/          application.properties defaults
backend/src/test/java/com/lending/   unit tests + MySQL integration tests
frontend/src/main/java/com/lending/
  SwingMain.java  desktop entry point: config → DB check → scheduler → Swing window
  Main.java       console entry point (same backend, menu UI)
  ui/             Swing screens, theme, worker helper and dialogs
  console/        legacy console menus and printing
docs/                                design document, ER diagram, test cases, audit/traceability
output/                              generated at runtime: application-forms/ and reports/
```

Maven compiles both `backend/src/main/java` and `frontend/src/main/java` into one runnable jar.

## Prerequisites

* JDK 17 or newer (`java -version`)
* Maven 3.8+ (`mvn -version`)
* MySQL 8 running locally

See **EXECUTION_GUIDE.md** for the full Windows walkthrough, including database setup,
IntelliJ import, terminal commands and troubleshooting.

## Quick start

```bat
:: 1. create database and schema (once)
mysql -u root -p -e "CREATE DATABASE lending_db"
mysql -u root -p lending_db < sql\schema.sql
mysql -u root -p lending_db < sql\seed.sql      :: optional demo data - run only once

:: 2. build the runnable jar
mvn clean package

:: 3. launch the Swing application
java -jar target\mini-loan-origination.jar
```

Optional business-date override:

```bat
java -Dbusiness.date=2026-10-26 -jar target\mini-loan-origination.jar
```

Console alternative (same backend):

```bat
java -cp target\mini-loan-origination.jar com.lending.Main
```

## Desktop screens

| Screen | What it does |
|---|---|
| Dashboard | Customer/application counters by status |
| Customers | Register and search by ID, name or mobile |
| Applications | Search/filter applications, edit DRAFTs, submit, view details/history |
| Credit Review | `UNDER_REVIEW` queue; approve to `CREDIT_APPROVAL` or reject with reason |
| Credit Approval | `CREDIT_APPROVAL` queue; final approval generates the Application Form |
| Disbursement | `APPROVED` queue; one-time disbursement plus rollback-failure demo |
| Reports | All six SQL reports with filters and CSV export |
| Utilities | Run overdue review / CoreDataPush manually, view alerts, core rows and run log |

User, reviewer and officer codes (e.g. `USR01`, `REV01`, `CRD01`, `OPS01`) are typed in;
there is no login, as the assignment does not require one.

## Background utilities

| Utility | When | What |
|---|---|---|
| Overdue review | daily at `utility.review.time`, and Utilities → Run Now | finds UNDER_REVIEW applications; creates one `REVIEW_OVERDUE` alert for each one waiting **more than 2 calendar days**; writes **all** pending reviews to `output/reports/pending_reviews_yyyyMMdd.csv` |
| CoreDataPush | at startup, then every 30 s, and Utilities → Run Now | copies each DISBURSED loan into `NG_CORE_BANKING` and moves it to EXIT, in one transaction per loan |

Both record each execution in `utility_runs` (idle 30-second polls are not logged, to keep the log readable).

## Generated files

* `output/application-forms/LOAN-yyyyMMdd-NNNN.txt`: the Application Form, created at credit approval
* `output/reports/pending_reviews_yyyyMMdd.csv`: the pending-review export (date = business date)

## Verification status in this environment

* `mvn clean package` — **BUILD SUCCESS**.
* `mvn test` — **83 tests passed, 0 failures**: 50 unit tests + 33 MySQL integration tests against
  `lending_test_db` (workflow, disbursement, reports, utilities).
* `java -jar target/mini-loan-origination.jar` — verified the jar starts, loads config and reports a
  clear database-connection error when MySQL is absent.
* Interactive Swing verification and screenshots still need a display session; see
  `docs/TEST_REPORT.md` for exactly what was and was not executed.

## Documentation

* `EXECUTION_GUIDE.md` — run it on Windows
* `docs/design-document.md` — architecture and design
* `docs/er-diagram.md` — Mermaid ER diagram
* `docs/REQUIREMENT_TRACEABILITY.md` — assignment requirement → implementation map
* `docs/CODE_AUDIT_REPORT.md` — backend audit findings and fixes
* `docs/TEST_REPORT.md` — verification evidence and limitations
* `docs/test-cases.md` — detailed test cases
* `docs/assumptions.md` — interpretation decisions
