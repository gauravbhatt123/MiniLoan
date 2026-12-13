package com.lending.dao;

import com.lending.model.CoreBankingEntry;
import com.lending.model.CoreBankingRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** SQL for the simulated NG_CORE_BANKING table. */
public class CoreBankingDao {

    public void insert(Connection connection, CoreBankingRecord record) throws SQLException {
        String sql = "INSERT INTO NG_CORE_BANKING (CustomerID, ApplicationID, CustomerName, Address, DOB, "
                + "KYCDetails, ApprovedAmount, DisbursedAmount, DisbursedDate, PushedAt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, record.getCustomerId());
            statement.setLong(2, record.getApplicationId());
            statement.setString(3, record.getCustomerName());
            statement.setString(4, record.getAddress());
            statement.setObject(5, record.getDateOfBirth());
            statement.setString(6, record.getKycDetails());
            statement.setBigDecimal(7, record.getApprovedAmount());
            statement.setBigDecimal(8, record.getDisbursedAmount());
            statement.setObject(9, record.getDisbursedDate());
            statement.setObject(10, record.getPushedAt());
            statement.executeUpdate();
        }
    }

    public CoreBankingRecord findByApplicationId(Connection connection, long applicationId) throws SQLException {
        String sql = "SELECT CustomerID, ApplicationID, CustomerName, Address, DOB, KYCDetails, ApprovedAmount, "
                + "DisbursedAmount, DisbursedDate, PushedAt FROM NG_CORE_BANKING WHERE ApplicationID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, applicationId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                CoreBankingRecord record = new CoreBankingRecord();
                record.setCustomerId(resultSet.getLong("CustomerID"));
                record.setApplicationId(resultSet.getLong("ApplicationID"));
                record.setCustomerName(resultSet.getString("CustomerName"));
                record.setAddress(resultSet.getString("Address"));
                record.setDateOfBirth(resultSet.getObject("DOB", LocalDate.class));
                record.setKycDetails(resultSet.getString("KYCDetails"));
                record.setApprovedAmount(resultSet.getBigDecimal("ApprovedAmount"));
                record.setDisbursedAmount(resultSet.getBigDecimal("DisbursedAmount"));
                record.setDisbursedDate(resultSet.getObject("DisbursedDate", LocalDate.class));
                record.setPushedAt(resultSet.getObject("PushedAt", LocalDateTime.class));
                return record;
            }
        }
    }

    /** Newest core-banking rows first, joined with the application number for monitoring. */
    public List<CoreBankingEntry> findRecent(Connection connection, int limit) throws SQLException {
        String sql = "SELECT cb.CoreBankingID, cb.ApplicationID, la.application_number, cb.CustomerID, "
                + "cb.CustomerName, cb.ApprovedAmount, cb.DisbursedAmount, cb.DisbursedDate, cb.PushedAt "
                + "FROM NG_CORE_BANKING cb JOIN loan_applications la ON la.application_id = cb.ApplicationID "
                + "ORDER BY cb.CoreBankingID DESC LIMIT ?";
        List<CoreBankingEntry> entries = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    CoreBankingEntry entry = new CoreBankingEntry();
                    entry.setCoreBankingId(resultSet.getLong("CoreBankingID"));
                    entry.setApplicationId(resultSet.getLong("ApplicationID"));
                    entry.setApplicationNumber(resultSet.getString("application_number"));
                    entry.setCustomerId(resultSet.getLong("CustomerID"));
                    entry.setCustomerName(resultSet.getString("CustomerName"));
                    entry.setApprovedAmount(resultSet.getBigDecimal("ApprovedAmount"));
                    entry.setDisbursedAmount(resultSet.getBigDecimal("DisbursedAmount"));
                    entry.setDisbursedDate(resultSet.getObject("DisbursedDate", LocalDate.class));
                    entry.setPushedAt(resultSet.getObject("PushedAt", LocalDateTime.class));
                    entries.add(entry);
                }
            }
        }
        return entries;
    }

    public int countByApplicationId(Connection connection, long applicationId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM NG_CORE_BANKING WHERE ApplicationID = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, applicationId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }
}
