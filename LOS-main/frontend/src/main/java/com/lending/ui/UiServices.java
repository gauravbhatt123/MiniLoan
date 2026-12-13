package com.lending.ui;

import com.lending.service.AlertService;
import com.lending.service.CoreBankingService;
import com.lending.service.CoreDataPushUtility;
import com.lending.service.CustomerService;
import com.lending.service.DashboardService;
import com.lending.service.DisbursementService;
import com.lending.service.EligibilityService;
import com.lending.service.LoanApplicationService;
import com.lending.service.OverdueReviewUtility;
import com.lending.service.ReportService;
import com.lending.service.ReviewService;
import com.lending.service.UtilityRunRecorder;

/** Shared service instances for the Swing screens. Services are stateless. */
public class UiServices {

    public final CustomerService customers = new CustomerService();
    public final LoanApplicationService applications = new LoanApplicationService();
    public final EligibilityService eligibility = new EligibilityService();
    public final ReviewService reviews = new ReviewService();
    public final DisbursementService disbursements = new DisbursementService();
    public final ReportService reports = new ReportService();
    public final DashboardService dashboard = new DashboardService();
    public final AlertService alerts = new AlertService();
    public final CoreBankingService coreBanking = new CoreBankingService();
    public final OverdueReviewUtility overdueReviews = new OverdueReviewUtility();
    public final CoreDataPushUtility corePush = new CoreDataPushUtility();
    public final UtilityRunRecorder utilityRuns = new UtilityRunRecorder();
}
