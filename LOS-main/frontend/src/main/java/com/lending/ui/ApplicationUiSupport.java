package com.lending.ui;

import com.lending.model.ApplicationHistory;
import com.lending.model.Customer;
import com.lending.model.Disbursement;
import com.lending.model.LoanApplication;

import java.util.List;

/** Shared loaders/dialog openers for application details and history. */
public class ApplicationUiSupport {

    private final UiServices services;

    public ApplicationUiSupport(UiServices services) {
        this.services = services;
    }

    public record DetailBundle(LoanApplication application, Customer customer, Disbursement disbursement) {
    }

    public DetailBundle loadDetails(String applicationNumber) throws Exception {
        LoanApplication application = services.applications.getByNumber(applicationNumber);
        Customer customer = services.customers.findById(application.getCustomerId());
        Disbursement disbursement = services.disbursements.findByApplicationId(application.getApplicationId());
        return new DetailBundle(application, customer, disbursement);
    }

    public void showDetails(java.awt.Component parent, String applicationNumber) {
        new UiWorker<>(() -> loadDetails(applicationNumber), bundle ->
                new ApplicationDetailsDialog(parent, bundle.customer(), bundle.application(),
                        bundle.disbursement()).setVisible(true),
                error -> UiDialogs.showError(parent, "Could not load details", error)).execute();
    }

    public void showHistory(java.awt.Component parent, String applicationNumber) {
        new UiWorker<>(() -> services.applications.getHistory(applicationNumber), history ->
                new ApplicationHistoryDialog(parent, applicationNumber, history).setVisible(true),
                error -> UiDialogs.showError(parent, "Could not load history", error)).execute();
    }
}
