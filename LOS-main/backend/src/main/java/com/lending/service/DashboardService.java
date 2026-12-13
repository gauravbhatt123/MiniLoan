package com.lending.service;

import com.lending.dao.CustomerDao;
import com.lending.dao.LoanApplicationDao;
import com.lending.model.ApplicationStatus;
import com.lending.model.DashboardSummary;
import com.lending.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;

/** Read-only counters shown on the Swing dashboard. */
public class DashboardService {

    private final CustomerDao customerDao = new CustomerDao();
    private final LoanApplicationDao applicationDao = new LoanApplicationDao();

    public DashboardSummary getSummary() throws SQLException {
        try (Connection connection = DatabaseUtil.getConnection()) {
            int totalCustomers = customerDao.countAll(connection);
            Map<ApplicationStatus, Integer> counts = new EnumMap<>(ApplicationStatus.class);
            for (ApplicationStatus status : ApplicationStatus.values()) {
                counts.put(status, applicationDao.countByStatus(connection, status));
            }
            return new DashboardSummary(totalCustomers, counts);
        }
    }
}
