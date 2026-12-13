# Requirement Traceability Matrix

Source: `Assignment_1_Lending.pdf` (primary) and `Lending_Assignment_Campus_Session.pdf` (walkthrough/rubric).
Page numbers refer to the assignment PDF. Status is for **this delivery environment**:

* **PASS** — implemented and verified by compilation, unit tests, MySQL integration tests or launch check.
* **NOT VERIFIED** — implemented and compiled, but the interactive Swing UI run / screenshots were not
  performed in this session.
* **PARTIAL / FAIL** — would mean missing or broken; none are intentionally left.

Latest verification: `mvn clean package` → **83 tests, 0 failures** (50 unit + 33 MySQL integration).

## 1. Technology and architecture

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| Java 17+ | p.1 | `maven.compiler.release=17`; Temurin 17 used for build | PASS | `mvn clean package` BUILD SUCCESS |
| JDBC + MySQL/SQL | p.1 | `DatabaseUtil`, `mysql-connector-j` 8.4.0 | PASS | compile + dependency packaged in jar; integration tests connect to MySQL |
| Menu-driven console; simple UI desired | p.1, p.5 optional | Console kept (`com.lending.Main`) + Swing desktop added | PASS | `com.lending.Main` and `com.lending.SwingMain` both compile |
| OOP, encapsulation, collections, exceptions, dates, BigDecimal, file handling, scheduled utility | p.1 | model/dao/service/util packages; `BigDecimal`; `BusinessDateUtil`; NIO files; `UtilityScheduler` | PASS | code audit + 50 unit tests |
| Prepared statements, joins, aggregation, constraints, transactions | p.1 | all DAO SQL uses `PreparedStatement`; joins/GROUP BY in `reports.sql`; PK/FK/UNIQUE/CHECK in `sql/schema.sql`; explicit commit/rollback | PASS | `sql/schema.sql`, DAO/service review, 33 integration tests |
| Separate model/service/DAO/console/utility code | p.1 | `model`, `dao`, `service`, `console`, `ui`, `util` packages | PASS | package layout |
| Swing desktop UI requested by user | user request | `com.lending.ui` screens call services only; no SQL/business rules in UI | NOT VERIFIED | compiles into jar; interactive display run still pending |

## 2. Workflow and application functions

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| Workflow DRAFT→UNDER_REVIEW→CREDIT_APPROVAL→DISBURSEMENT→CORE_BANKING_PUSH→EXIT | p.1-p.2 | `ApplicationStatus` + services enforce transitions; `DISBURSED`/`CORE_BANKING_PUSH`/`EXIT` added | PASS | `LoanWorkflowIntegrationTest`, `UtilityIntegrationTest` |
| Rejection paths and permitted transitions | p.2 | reviewer/credit reject with reason; auto-reject on failed eligibility; invalid transitions rejected | PASS | `ReviewService`, `WorkflowHelper`; integration tests |
| Create/search customers by ID/name/mobile | p.2 | `CustomerService` + Customer screen | PASS | `CustomerValidationTest`, `LoanWorkflowIntegrationTest` |
| Capture name, DOB, mobile; unique mobile; future DOB rejected | p.2-p.3 | `CustomerService.validateCustomerDetails`, `UNIQUE(mobile)` | PASS | `CustomerValidationTest` + DB uniqueness in integration tests |
| Create DRAFT with customer/product/amount/tenure/income/obligations | p.2 | `LoanApplicationDialog` + `LoanApplicationService.createDraft` | PASS | `LoanApplicationService`; integration tests |
| PERSONAL and EDUCATION products | p.2-p.3 | `LoanProduct`, product rules in config | PASS | unit tests for both products |
| Show application details and history | p.2 | details/history dialogs + `application_history` audit rows | PASS | `ApplicationDetailsDialog`, `ApplicationHistoryDialog`; history asserted in integration tests |
| Edit only in DRAFT | p.2-p.3 | `editDraft` requires DRAFT under row lock | PASS | `LoanApplicationService`; `LoanWorkflowIntegrationTest` |
| On submission validate, calculate EMI/eligibility, store assessment, move to UNDER_REVIEW or REJECTED | p.2-p.3 | `LoanApplicationService.submit` single transaction | PASS | `LoanWorkflowIntegrationTest` |
| Display all failed rules | p.2-p.3 | `EligibilityResultDialog` lists every reason; reasons stored | PASS | `EligibilityServiceTest` + stored `eligibility_reasons` |
| Reviewer approve/reject UNDER_REVIEW; rejection reason required | p.2 | `ReviewPanel` + `ReviewService` | PASS | `ReviewService`; integration tests |
| Approval retains requested amount and tenure | p.3 | credit approval sets `approved_amount = requested_amount` | PASS | `ReviewService`; integration tests |
| Disburse APPROVED once, unique reference, full amount, atomic, confirmation fields | p.2-p.4 | `DisbursementPanel` + `DisbursementService`; UNIQUE constraints | PASS | `DisbursementIntegrationTest` |
| Store disbursement and move to DISBURSED atomically | p.2 | one transaction: insert disbursement + status + history | PASS | `DisbursementIntegrationTest` |

## 3. Lending rules and calculations

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| Configurable business date default today | p.3 | `business.date` config + `BusinessDateUtil` | PASS | `SmallUtilitiesTest` |
| Business timestamps use business date + current time | p.3 | `BusinessDateUtil.now()` | PASS | code audit |
| Age 21-60 completed years on submission | p.3 | `EligibilityService.checkAge`, `Period.between` | PASS | `EligibilityServiceTest` boundary tests |
| Mobile exactly 10 digits and unique | p.3 | validation + UNIQUE/CHECK | PASS | `CustomerValidationTest` + integration uniqueness |
| Reject future DOB | p.3 | `CustomerService` | PASS | `CustomerValidationTest` |
| PERSONAL limits 50k-5L, 12-60m, income ≥20k, 12% | p.3 | `application.properties` `personal.*` | PASS | `EligibilityServiceTest` |
| EDUCATION limits 1L-10L, 12-84m, income ≥15k, 10%, no co-borrower | p.3 | `education.*`; co-borrower not supported | PASS | `EligibilityServiceTest` |
| Income positive, obligations nonnegative, tenure whole number | p.3 | `EligibilityService` checks | PASS | `EligibilityServiceTest` |
| One active application per customer/product; active = DRAFT/UNDER_REVIEW/APPROVED (+CREDIT_APPROVAL) | p.3 | `countActiveApplications` under customer row lock | PASS | `LoanWorkflowIntegrationTest`; interpretation in `docs/assumptions.md` |
| EMI formula | p.3 | `FinancialCalculator.calculateEmi` | PASS | `FinancialCalculatorTest`; worked example 8,884.88 |
| FOIR formula and ≤50% eligible | p.3 | `FinancialCalculator.calculateFoirPercentage`, rounding-free limit check | PASS | `FinancialCalculatorTest`, `EligibilityServiceTest` |
| Worked example EMI/FOIR | p.3 | 1,00,000/12m/12% → 8,884.88; FOIR 46.28% pass, 52.95% fail | PASS | unit tests |
| Indian amount format `##,##,###.##` | p.3 | `CurrencyFormatter.formatIndian` | PASS | `CurrencyFormatterTest` |
| Store inputs and result used at submission | p.3 | assessment columns saved on application | PASS | `LoanApplicationDao.saveAssessment`; integration tests |

## 4. Database and SQL reports

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| Six logical tables + NG_CORE_BANKING; suitable keys/FK/NOT NULL/UNIQUE | p.4 | `sql/schema.sql` 7 tables | PASS | constraints in schema; `lending_test_db` created and reset by tests |
| Suggested fields may be extended | p.4 | added address/KYC on customer, branch fields, assessment/decision fields | PASS | schema review |
| Six parameterized queries in reports.sql exposed through app | p.4 | `sql/reports.sql` loaded by `ReportDao`; `ReportsPanel` runs all six | PASS | `ReportIntegrationTest`; `ReportService` maps filters |
| Report 1 application register filter product/status | p.4 | `report1_application_register` + UI filters | PASS | `ReportIntegrationTest` |
| Report 2 pipeline by product/status and branch/product | p.4 | `report2a`, `report2b` | PASS | `ReportIntegrationTest` |
| Report 3 daily/monthly/quarterly/branch disbursement for date range | p.4 | `report3_*` + UI date/grouping | PASS | `ReportIntegrationTest` |
| Report 4 overdue reviews >2 days with customer/amount/days waiting | p.4 | `report4_overdue_reviews` + Utilities pending tab | PASS | `UtilityIntegrationTest`, `ReportIntegrationTest` |
| Report 5 customers without disbursement once | p.4 | `report5_customers_without_disbursement` EXISTS/NOT EXISTS | PASS | `ReportIntegrationTest` |
| Report 6 repeat applicants GROUP BY/HAVING | p.4 | `report6_repeat_applicants` | PASS | `ReportIntegrationTest` |

## 5. Background utilities

| Requirement | PDF | Implementation | Status | Evidence / Action |
|---|---|---|---|---|
| ScheduledExecutorService daily at configurable time | p.5 | `UtilityScheduler.scheduleAtFixedRate` at `utility.review.time` | PASS | scheduler maths in `SmallUtilitiesTest`; scheduler starts in `SwingMain` |
| Find UNDER_REVIEW, alert if >2 calendar days, keep status unchanged | p.5 | `OverdueReviewUtility` + `isOverdue` | PASS | `UtilityIntegrationTest` |
| One persistent REVIEW_OVERDUE alert per application, no duplicates | p.5 | `UNIQUE(application_id, alert_type)` + `insertIfAbsent` | PASS | `UtilityIntegrationTest` repeat-run case |
| Export all pending reviews to CSV openable in Excel | p.5 | `pending_reviews_yyyyMMdd.csv` via `CsvUtil` | PASS | `UtilityIntegrationTest` CSV case |
| Run Utility Now uses same logic | p.5 | Utilities → Run Overdue Utility Now calls same `run()` | PASS | same service method; UI button wired in `UtilitiesPanel` |
| CoreDataPush continuously running for DISBURSED cases | p.5 | `scheduleWithFixedDelay` every 30s + manual run | PASS | `UtilityIntegrationTest`; scheduler in `SwingMain` |
| Push fields to NG_CORE_BANKING then move to EXIT | p.5 | `CoreDataPushUtility` per-application transaction | PASS | `UtilityIntegrationTest` |
| No missed or duplicate records | p.5 | status-driven pickup, row locks, UNIQUE(ApplicationID), insert-or-verify | PASS | `UtilityIntegrationTest` |

## 6. Verification scenarios (p.5)

| Scenario | Status | Evidence / Action |
|---|---|---|
| Product min/max boundaries | PASS | `EligibilityServiceTest` |
| Ages 20, 21, 60, 61 | PASS | `EligibilityServiceTest` |
| Duplicate mobile | PASS | `CustomerValidationTest` + integration uniqueness |
| Duplicate active application | PASS | `LoanWorkflowIntegrationTest` |
| Worked EMI example | PASS | `FinancialCalculatorTest` |
| FOIR exactly 50% and above | PASS | `FinancialCalculatorTest`, `EligibilityServiceTest` |
| Invalid transitions | PASS | `LoanWorkflowIntegrationTest` |
| Missing rejection reason | PASS | `LoanWorkflowIntegrationTest` |
| Duplicate and repeated disbursement | PASS | `DisbursementIntegrationTest` |
| Controlled transaction failure + full rollback | PASS | `DisbursementIntegrationTest` + `simulateFailure` |
| Review ages 2 and 3 days | PASS | `UtilityIntegrationTest` |
| Repeat utility execution without duplicate alerts | PASS | `UtilityIntegrationTest` |
| Persistence after restart | PASS | data lives in MySQL tables; integration tests reset/reseed `lending_test_db` |

## 7. Build and deliverables

| Deliverable | Status | Evidence |
|---|---|---|
| Runnable jar | PASS | `target/mini-loan-origination.jar` built; `java -jar` starts and reports DB status correctly |
| README / EXECUTION_GUIDE | PASS | `README.md`, `EXECUTION_GUIDE.md` |
| Design doc / ER diagram / audit / traceability / test report | PASS | `docs/*` |
| UI screenshots | NOT VERIFIED | capture after first interactive DB-backed run |
| Full end-to-end UI verification | NOT VERIFIED | requires a display session and manual clicking through Swing screens |
