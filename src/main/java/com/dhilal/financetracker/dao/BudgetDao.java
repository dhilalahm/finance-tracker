package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.Budget;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

public interface BudgetDao {

    void save(Budget budget) throws SQLException;

    void delete(long id) throws SQLException;

    List<Budget> findByMonth(YearMonth month) throws SQLException;
}