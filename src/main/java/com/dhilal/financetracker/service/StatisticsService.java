package com.dhilal.financetracker.service;

import com.dhilal.financetracker.dao.StatisticsDao;
import com.dhilal.financetracker.model.CategoryTotal;
import com.dhilal.financetracker.model.MonthlySummary;
import com.dhilal.financetracker.model.TransactionType;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class StatisticsService {

    private final StatisticsDao statisticsDao;

    public StatisticsService(StatisticsDao statisticsDao) {
        this.statisticsDao = statisticsDao;
    }

    public MonthlySummary getSummary(YearMonth month) throws SQLException {
        long income = statisticsDao.findTotal(month, TransactionType.INCOME);
        long expenses = statisticsDao.findTotal(month, TransactionType.EXPENSE);
        return new MonthlySummary(month, income, expenses);
    }

    public List<CategoryTotal> getExpensesByCategory(YearMonth month) throws SQLException {
        return statisticsDao.findExpensesByCategory(month);
    }

    public List<MonthlySummary> getTrend(YearMonth lastMonth, int numberOfMonths) throws SQLException {
        List<MonthlySummary> trend = new ArrayList<>();
        for (int i = numberOfMonths - 1; i >= 0; i--) {
            trend.add(getSummary(lastMonth.minusMonths(i)));
        }
        return trend;
    }
}
