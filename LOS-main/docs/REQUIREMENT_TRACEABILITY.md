# Requirement Traceability Matrix

Source: `Assignment_1_Lending.pdf` (primary) and `Lending_Assignment_Campus_Session.pdf` (walkthrough/rubric).
Page numbers refer to the assignment PDF. Status is for **this delivery environment**:

* **PASS** — implemented and verified by compilation, unit tests or launch check in this session.
* **NOT VERIFIED** — implemented, but requires a reachable MySQL server / interactive UI run that was not
  available here. Prior console evidence exists in `docs/test-cases.md`.
* **PARTIAL / FAIL** — would mean missing or broken; none are intentionally left.

## 1. Technology and architecture

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| Java 17+ | p.1 | `maven.compiler.release=17`; Temurin 17.0.21.1 used for build | PASS | `mvn clean package` BUILD SUCCESS |
| JDBC + MySQL/SQL | p.1 | `DatabaseUtil`, `mysql-connector-j` 8.4.0 | PASS | compile + dependency packaged in jar |
| Menu-driven console; simple UI desired | p.1, p.5 optional | Console kept (`com.lending.Main`) + Swing desktop added | PASS | `com.lending.Main` and `com.lending.SwingMain` both compile |
| OOP, encapsulation, collections, exceptions, dates, BigDecimal, file handling, scheduled utility | p.1 | model/dao/service/util packages; `BigDecimal`; `BusinessDateUtil`; NIO files; `UtilityScheduler` | PASS | code audit + 50 unit tests |
| Prepared statements, joins, aggregation, constraints, transactions | p.1 | all DAO SQL uses `PreparedStatement`; joins/GROUP BY in `reports.sql`; PK/FK/UNIQUE/CHECK in `sql/schema.sql`; explicit commit/rollback | PASS (code) / DB verify pending | `sql/schema.sql`, DAO/service review |
| Separate model/service/DAO/console/utility code | p.1 | `model`, `dao`, `service`, `console`, `ui`, `util` packages | PASS | package layout |
| Swing desktop UI requested by user | user request | `com.lending.ui` screens call services only; no SQL/business rules in UI | NOT VERIFIED | needs MySQL + display run |

## 2. Workflow and application functions

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| Workflow DRAFT→UNDER_REVIEW→CREDIT_APPROVAL→DISBURSEMENT→CORE_BANKING_PUSH→EXIT | p.1-p.2 | `ApplicationStatus` + services enforce transitions; `DISBURSED`/`CORE_BANKING_PUSH`/`EXIT` added | NOT VERIFIED | `LoanApplicationService`, `ReviewService`, `CoreDataPushUtility`; needs DB run |
| Rejection paths and permitted transitions | p.2 | reviewer/credit reject with reason; auto-reject on failed eligibility; invalid transitions rejected | NOT VERIFIED | `ReviewService`, `WorkflowHelper`; prior evidence `docs/test-cases.md` |
| Create/search customers by ID/name/mobile | p.2 | `CustomerService` + Customer screen | NOT VERIFIED | needs DB run |
| Capture name, DOB, mobile; unique mobile; future DOB rejected | p.2-p.3 | `CustomerService.validateCustomerDetails`, `UNIQUE(mobile)` | PASS (validation logic) | `CustomerValidationTest` 8 tests passed; DB uniqueness pending |
| Create DRAFT with customer/product/amount/tenure/income/obligations | p.2 | `LoanApplicationDialog` + `LoanApplicationService.createDraft` | NOT VERIFIED | needs DB run |
| PERSONAL and EDUCATION products | p.2-p.3 | `LoanProduct`, product rules in config | PASS | unit tests for both products |
| Show application details and history | p.2 | details/history dialogs + `application_history` audit rows | NOT VERIFIED | needs DB run |
| Edit only in DRAFT | p.2-p.3 | `editDraft` requires DRAFT under row lock | NOT VERIFIED | `LoanApplicationService`; prior test evidence |
| On submission validate, calculate EMI/eligibility, store assessment, move to UNDER_REVIEW or REJECTED | p.2-p.3 | `LoanApplicationService.submit` single transaction | NOT VERIFIED | needs DB run |
| Display all failed rules | p.2-p.3 | `EligibilityResultDialog` lists every reason; reasons stored | PASS (logic) / UI pending | `EligibilityServiceTest` 20 tests passed |
| Reviewer approve/reject UNDER_REVIEW; rejection reason required | p.2 | `ReviewPanel` + `ReviewService` | NOT VERIFIED | needs DB run |
| Approval retains requested amount and tenure | p.3 | credit approval sets `approved_amount = requested_amount` | NOT VERIFIED | `ReviewService` |
| Disburse APPROVED once, unique reference, full amount, atomic, confirmation fields | p.2-p.4 | `DisbursementPanel` + `DisbursementService`; UNIQUE constraints | NOT VERIFIED | needs DB run |
| Store disbursement and move to DISBURSED atomically | p.2 | one transaction: insert disbursement + status + history | NOT VERIFIED | `DisbursementService` |

## 3. Lending rules and calculations

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| Configurable business date default today | p.3 | `business.date` config + `BusinessDateUtil` | PASS | `SmallUtilitiesTest` |
| Business timestamps use business date + current time | p.3 | `BusinessDateUtil.now()` | PASS | code audit |
| Age 21-60 completed years on submission | p.3 | `EligibilityService.checkAge`, `Period.between` | PASS | `EligibilityServiceTest` boundary tests |
| Mobile exactly 10 digits and unique | p.3 | validation + UNIQUE/CHECK | PASS (validation) / DB pending | `CustomerValidationTest` |
| Reject future DOB | p.3 | `CustomerService` | PASS | `CustomerValidationTest` |
| PERSONAL limits 50k-5L, 12-60m, income ≥20k, 12% | p.3 | `application.properties` `personal.*` | PASS | `EligibilityServiceTest` |
| EDUCATION limits 1L-10L, 12-84m, income ≥15k, 10%, no co-borrower | p.3 | `education.*`; co-borrower not supported | PASS | `EligibilityServiceTest` |
| Income positive, obligations nonnegative, tenure whole number | p.3 | `EligibilityService` checks | PASS | `EligibilityServiceTest` |
| One active application per customer/product; active = DRAFT/UNDER_REVIEW/APPROVED (+CREDIT_APPROVAL) | p.3 | `countActiveApplications` under customer row lock | NOT VERIFIED | needs DB run; interpretation in `docs/assumptions.md` |
| EMI formula | p.3 | `FinancialCalculator.calculateEmi` | PASS | `FinancialCalculatorTest`; worked example 8,884.88 |
| FOIR formula and ≤50% eligible | p.3 | `FinancialCalculator.calculateFoirPercentage`, rounding-free limit check | PASS | `FinancialCalculatorTest`, `EligibilityServiceTest` |
| Worked example EMI/FOIR | p.3 | 1,00,000/12m/12% → 8,884.88; FOIR 46.28% pass, 52.95% fail | PASS | unit tests |
| Indian amount format `##,##,###.##` | p.3 | `CurrencyFormatter.formatIndian` | PASS | `CurrencyFormatterTest` |
| Store inputs and result used at submission | p.3 | assessment columns saved on application | NOT VERIFIED | `LoanApplicationDao.saveAssessment`; needs DB run |

## 4. Database and SQL reports

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| Six logical tables + NG_CORE_BANKING; suitable keys/FK/NOT NULL/UNIQUE | p.4 | `sql/schema.sql` 7 tables | PASS (schema reviewed) / DB pending | constraints in schema; needs DB run |
| Suggested fields may be extended | p.4 | added address/KYC on customer, branch fields, assessment/decision fields | PASS | schema review |
| Six parameterized queries in reports.sql exposed through app | p.4 | `sql/reports.sql` loaded by `ReportDao`; `ReportsPanel` runs all six | NOT VERIFIED | needs DB run; ReportService maps filters |
| Report 1 application register filter product/status | p.4 | `report1_application_register` + UI filters | NOT VERIFIED | needs DB run |
| Report 2 pipeline by product/status and branch/product | p.4 | `report2a`, `report2b` | NOT VERIFIED | needs DB run |
| Report 3 daily/monthly/quarterly/branch disbursement for date range | p.4 | `report3_*` + UI date/grouping | NOT VERIFIED | needs DB run |
| Report 4 overdue reviews >2 days with customer/amount/days waiting | p.4 | `report4_overdue_reviews` + Utilities pending tab | NOT VERIFIED | needs DB run |
| Report 5 customers without disbursement once | p.4 | `report5_customers_without_disbursement` EXISTS/NOT EXISTS | NOT VERIFIED | needs DB run |
| Report 6 repeat applicants GROUP BY/HAVING | p.4 | `report6_repeat_applicants` | NOT VERIFIED | needs DB run |

## 5. Background utilities

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| ScheduledExecutorService daily at configurable time | p.5 | `UtilityScheduler.scheduleAtFixedRate` at `utility.review.time` | PASS (code) / run pending | scheduler maths in `SmallUtilitiesTest` |
| Find UNDER_REVIEW, alert if >2 calendar days, keep status unchanged | p.5 | `OverdueReviewUtility` + `isOverdue` | NOT VERIFIED | needs DB run |
| One persistent REVIEW_OVERDUE alert per application, no duplicates | p.5 | `UNIQUE(application_id, alert_type)` + `insertIfAbsent` | NOT VERIFIED | needs DB run |
| Export all pending reviews to CSV openable in Excel | p.5 | `pending_reviews_yyyyMMdd.csv` via `CsvUtil` | NOT VERIFIED | needs DB run |
| Run Utility Now uses same logic | p.5 | Utilities → Run Overdue Utility Now calls same `run()` | NOT VERIFIED | needs UI/DB run |
| CoreDataPush continuously running for DISBURSED cases | p.5 | `scheduleWithFixedDelay` every 30s + manual run | NOT VERIFIED | needs DB run |
| Push fields to NG_CORE_BANKING then move to EXIT | p.5 | `CoreDataPushUtility` per-application transaction | NOT VERIFIED | needs DB run |
| No missed or duplicate records | p.5 | status-driven pickup, row locks, UNIQUE(ApplicationID), insert-or-verify | NOT VERIFIED | needs DB run |

## 6. Verification scenarios (p.5)

| Scenario | Status | Evidence / Action |
|---|---|---|
| Product min/max boundaries | PASS | `EligibilityServiceTest` |
| Ages 20, 21, 60, 61 | PASS | `EligibilityServiceTest` |
| Duplicate mobile | PASS (validation) / DB pending | `CustomerValidationTest`; UNIQUE pending DB run |
| Duplicate active application | NOT VERIFIED | needs DB run; service locks customer row |
| Worked EMI example | PASS | `FinancialCalculatorTest` |
| FOIR exactly 50% and above | PASS | `FinancialCalculatorTest`, `EligibilityServiceTest` |
| Invalid transitions | NOT VERIFIED | needs DB run; `WorkflowHelper.requireStatus` |
| Missing rejection reason | NOT VERIFIED | needs DB run; `ReviewService.requireReason` |
| Duplicate and repeated disbursement | NOT VERIFIED | needs DB run; UNIQUE constraints + service checks |
| Controlled transaction failure + full rollback | NOT VERIFIED | needs DB run; `DisbursementService.simulateFailure` + UI button |
| Review ages 2 and 3 days | NOT VERIFIED | needs DB run; `OverdueReviewUtility.isOverdue` unit-covered indirectly |
| Repeat utility execution without duplicate alerts | NOT VERIFIED | needs DB run; UNIQUE alert key |
| Persistence after restart | NOT VERIFIED | needs DB run |

## 7. Build and deliverables

| Deliverable | Status | Evidence |
|---|---|---|
| Runnable jar | PASS | `target/mini-loan-origination.jar` built; `java -jar` starts and reports DB status correctly |
| README / EXECUTION_GUIDE | PASS | `README.md`, `EXECUTION_GUIDE.md` |
| Design doc / ER diagram / audit / traceability / test report | PASS | `docs/*` |
| UI screenshots | NOT VERIFIED | no display+MySQL in this environment; capture after first DB-backed run |
| Full end-to-end UI verification | NOT VERIFIED | requires MySQL 8 and a display session |
