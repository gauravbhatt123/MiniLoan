package com.lending.dao;

import com.lending.model.SystemAlert;
import com.lending.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** SQL for the system_alerts table. */
public class AlertDao {

    /**
     * Creates the alert only if this application does not already have one of this type.
     * Returns true if a new alert was created, false if it already existed.
     *
     * The SELECT avoids a needless failed INSERT in the normal case. The UNIQUE
     * (application_id, alert_type) constraint is the real guarantee: if two runs
     * race past the SELECT, the second INSERT fails with a duplicate-key error,
     * which we treat as "already exists".
     */
    public boolean insertIfAbsent(Connection connection, long applicationId, String alertType,
                                  LocalDateTime createdAt) throws SQLException {
        if (exists(connection, applicationId, alertType)) {
            return false;
        }
        String sql = "INSERT INTO system_alerts (application_id, alert_type, created_at) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, applicationId);
            statement.setString(2, alertType);
            statement.setObject(3, createdAt);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (DatabaseUtil.isDuplicateKeyError(e)) {
                return false;
            }
            throw e;
        }
    }

    public boolean exists(Connection connection, long applicationId, String alertType) throws SQLException {
        String sql = "SELECT 1 FROM system_alerts WHERE application_id = ? AND alert_type = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, applicationId);
            statement.setString(2, alertType);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    /** Newest alerts first, joined with application number and customer name for display. */
    public List<SystemAlert> findRecent(Connection connection, int limit) throws SQLException {
        String sql = "SELECT a.alert_id, a.application_id, la.application_number, c.name AS customer_name, "
                + "a.alert_type, a.created_at FROM system_alerts a "
                + "JOIN loan_applications la ON la.application_id = a.application_id "
                + "JOIN customers c ON c.customer_id = la.customer_id "
                + "ORDER BY a.alert_id DESC LIMIT ?";
        List<SystemAlert> alerts = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    SystemAlert alert = new SystemAlert();
                    alert.setAlertId(resultSet.getLong("alert_id"));
                    alert.setApplicationId(resultSet.getLong("application_id"));
                    alert.setApplicationNumber(resultSet.getString("application_number"));
                    alert.setCustomerName(resultSet.getString("customer_name"));
                    alert.setAlertType(resultSet.getString("alert_type"));
                    alert.setCreatedAt(resultSet.getObject("created_at", LocalDateTime.class));
                    alerts.add(alert);
                }
            }
        }
        return alerts;
    }

    public int countByType(Connection connection, String alertType) throws SQLException {
        String sql = "SELECT COUNT(*) FROM system_alerts WHERE alert_type = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, alertType);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }
}
