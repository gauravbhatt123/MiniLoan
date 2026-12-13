package com.lending.service;

import com.lending.dao.CoreBankingDao;
import com.lending.model.CoreBankingEntry;
import com.lending.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Read-only monitoring of records already pushed to NG_CORE_BANKING. */
public class CoreBankingService {

    private final CoreBankingDao coreBankingDao = new CoreBankingDao();

    public List<CoreBankingEntry> findRecentEntries(int limit) throws SQLException {
        try (Connection connection = DatabaseUtil.getConnection()) {
            return coreBankingDao.findRecent(connection, limit);
        }
    }
}
