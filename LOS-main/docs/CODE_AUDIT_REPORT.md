# Code Audit Report

Audit scope: the existing CLI-based Java + MySQL project before Swing integration, then the changes made
to support the desktop UI while preserving the backend.

## 1. What was already correct

The pre-existing backend was unusually complete and was **preserved**, not rewritten:

* Layered architecture: `model` → `dao` → `service` → `console`/`ui` → `util`.
* Plain JDBC with `PreparedStatement` everywhere; no string-built SQL values.
* Explicit transactions with `connection.setAutoCommit(false)`, `commit()` and centralized rollback.
* Row locking (`SELECT ... FOR UPDATE`) for workflow operations and duplicate-application checks.
* `BigDecimal` money handling, `BusinessDateUtil` business date and `FinancialCalculator` EMI/FOIR.
* `EligibilityService` collects **all** failed rules instead of failing fast.
* Workflow services enforce status transitions and write `application_history` rows atomically.
* `DisbursementService` enforces one disbursement per application, globally unique references and a
  controlled rollback demonstration.
* `OverdueReviewUtility` creates deduplicated persistent alerts and exports CSV; `CoreDataPushUtility`
  pushes to `NG_CORE_BANKING` and moves cases to `EXIT` with insert-or-verify idempotency.
* `sql/reports.sql` contains all six parameterized reports and is loaded from the classpath by `ReportDao`.
* `sql/schema.sql` defines PK/FK/UNIQUE/CHECK constraints; `sql/seed.sql` provides demo data.
* JUnit 5 tests existed for calculators, eligibility, validation, dates, CSV and scheduler maths.

## 2. Gaps found

| Area | Finding | Severity |
|---|---|---|
| UI-facing queries | No service/DAO methods for dashboard counters, filtered application summaries, alert list, recent utility runs or core-banking monitoring | Medium — blocked Swing screens |
| Utilities API | `OverdueReviewUtility` could run/export inside `run()` but had no read-only pending-review/export helpers for the UI | Low |
| Core banking monitoring | `NG_CORE_BANKING` inserts existed, but no recent-entry reader for the UI | Low |
| Executable entry point | Jar main class was the console `com.lending.Main`; a desktop entry point was needed | Medium |
| Swing UI | Entire desktop interface was missing | High — core deliverable |
| Build verification | Environment initially had no JDK/Maven; portable JDK 17 + Maven 3.9.9 were used for verification | Environment |

## 3. Corrections and additions made

Backend additions (no business-rule changes):

* `LoanApplicationDao.findSummaries(...)` + `ApplicationSummary` for filtered application lists.
* `LoanApplicationService.searchApplications(...)`, `listByStatus(...)`.
* `DashboardService` + `DashboardSummary` for dashboard counters.
* `AlertService.findAll()/findRecentAlerts(...)`, `AlertDao.findRecent(...)`.
* `CoreBankingService.findRecentEntries(...)`, `CoreBankingDao.findRecent(...)`, `CoreBankingEntry`.
* `OverdueReviewUtility.findPendingReviews()` and `exportPendingReviewsCsv()`; CSV row building was
  refactored so manual export and scheduled run share the same format.
* `UtilityRunRecorder.findRecentRuns(...)` exposure through `UiServices` for the run log.

Desktop UI additions (`com.lending.ui`):

* `SwingMain` entry point: config validation → schema check → scheduler → `MainFrame`.
* `MainFrame` with left navigation and `CardLayout` content.
* Screens: `DashboardPanel`, `CustomerPanel`, `ApplicationPanel`, `ReviewPanel`,
  `CreditApprovalPanel`, `DisbursementPanel`, `ReportsPanel`, `UtilitiesPanel`.
* Dialogs: `CustomerDialog`, `CustomerPickerDialog`, `LoanApplicationDialog`,
  `ApplicationDetailsDialog`, `ApplicationHistoryDialog`, `EligibilityResultDialog`.
* Support classes: `UiTheme`, `UiDialogs`, `UiWorker` (`SwingWorker`), `UiPanel`, `Refreshable`,
  `UiServices`, `ObjectTableModel`, `ApplicationQueueTable`, `ApplicationUiSupport`.

Build change:

* `pom.xml` shade `mainClass` changed from `com.lending.Main` to `com.lending.SwingMain`.
  `reports.sql` was already packaged as a resource.

## 4. UI architecture compliance

* No SQL is written in button listeners or Swing components.
* No eligibility/EMI/FOIR calculations are duplicated in the UI; previews call `EligibilityService`.
* All writes go through existing services (`CustomerService`, `LoanApplicationService`, `ReviewService`,
  `DisbursementService`, utilities).
* Long-running DB/utility calls run in `UiWorker` (`SwingWorker`) and report back on the EDT.
* The backend remains independent of Swing; the console entry point still works unchanged.

## 5. Issues found during compile verification and fixed

* `JDialog` owner type: `SwingUtilities.getWindowAncestor` returns `Window`; dialogs now use the
  `JDialog(Window, String, Dialog.ModalityType)` constructor.
* Void service methods could not be used directly as value-returning worker suppliers; affected calls
  were wrapped to return `null` after completion.
* `ReportService` methods throw `SQLException`; the report supplier type was corrected to the
  throwing supplier used by `UiWorker`.
* `ApplicationSummary` does not expose `getRequestedAmount()`; the disbursement confirmation now reads
  the amount through `getApplication()`.
* Missing UI helpers/constants were added (`ObjectTableModel.setColumns`, `UiTheme.titleFont`,
  `UiTheme.NAV_ACCENT`, `UiTheme.date`, `UiDialogs.showWarning`, `AlertService.findAll`).

## 6. Remaining limitations

* No MySQL server is installed in this environment, so database-backed runtime verification and UI
  screenshots could not be executed here. Unit tests, compilation and jar launch were verified.
* The Swing UI uses system file dialogs/paths for generated forms and CSV exports; output still goes to
  the configured `output/` directories.
