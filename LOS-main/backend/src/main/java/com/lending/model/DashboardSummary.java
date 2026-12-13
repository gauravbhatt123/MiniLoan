package com.lending.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Dashboard counters: total customers plus application counts by status. */
public class DashboardSummary {

    private final int totalCustomers;
    private final Map<ApplicationStatus, Integer> applicationsByStatus;

    public DashboardSummary(int totalCustomers, Map<ApplicationStatus, Integer> applicationsByStatus) {
        this.totalCustomers = totalCustomers;
        this.applicationsByStatus = Collections.unmodifiableMap(new EnumMap<>(applicationsByStatus));
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public int getApplicationCount(ApplicationStatus status) {
        return applicationsByStatus.getOrDefault(status, 0);
    }

    public int getTotalApplications() {
        int total = 0;
        for (int count : applicationsByStatus.values()) {
            total += count;
        }
        return total;
    }

    public int getPendingApplications() {
        return getApplicationCount(ApplicationStatus.UNDER_REVIEW)
                + getApplicationCount(ApplicationStatus.CREDIT_APPROVAL);
    }

    public int getApprovedApplications() {
        return getApplicationCount(ApplicationStatus.APPROVED);
    }

    public int getRejectedApplications() {
        return getApplicationCount(ApplicationStatus.REJECTED);
    }

    public int getDisbursedApplications() {
        return getApplicationCount(ApplicationStatus.DISBURSED)
                + getApplicationCount(ApplicationStatus.CORE_BANKING_PUSH)
                + getApplicationCount(ApplicationStatus.EXIT);
    }
}
