package com.lending.service;

import com.lending.dao.AlertDao;
import com.lending.model.SystemAlert;
import com.lending.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Read-only access to persistent system alerts for the desktop UI. */
public class AlertService {

    private final AlertDao alertDao = new AlertDao();

    public List<SystemAlert> findAll() throws SQLException {
        return findRecentAlerts(200);
    }

    public List<SystemAlert> findRecentAlerts(int limit) throws SQLException {
        try (Connection connection = DatabaseUtil.getConnection()) {
            return alertDao.findRecent(connection, limit);
        }
    }
}
