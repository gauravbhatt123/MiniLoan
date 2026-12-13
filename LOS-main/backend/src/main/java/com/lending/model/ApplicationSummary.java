package com.lending.model;

/**
 * An application row shown in lists, enriched with the customer's name.
 * The complete LoanApplication object is kept so every workflow field remains available.
 */
public class ApplicationSummary {

    private final LoanApplication application;
    private final String customerName;

    public ApplicationSummary(LoanApplication application, String customerName) {
        this.application = application;
        this.customerName = customerName;
    }

    public LoanApplication getApplication() {
        return application;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getApplicationNumber() {
        return application.getApplicationNumber();
    }

    public ApplicationStatus getStatus() {
        return application.getStatus();
    }
}
