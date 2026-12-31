package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.CategoryTotal;
import com.dhilal.financetracker.model.TransactionType;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

public interface StatisticsDao {

    long findTotal(YearMonth month, TransactionType type) throws SQLException;

    List<CategoryTotal> findExpensesByCategory(YearMonth month) throws SQLException;
}
