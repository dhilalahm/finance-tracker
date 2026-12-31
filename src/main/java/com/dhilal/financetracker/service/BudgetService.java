package com.dhilal.financetracker.service;

import com.dhilal.financetracker.dao.BudgetDao;
import com.dhilal.financetracker.dao.CategoryDao;
import com.dhilal.financetracker.dao.StatisticsDao;
import com.dhilal.financetracker.model.Budget;
import com.dhilal.financetracker.model.BudgetStatus;
import com.dhilal.financetracker.model.Category;
import com.dhilal.financetracker.model.CategoryTotal;
import com.dhilal.financetracker.model.TransactionType;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BudgetService {

    private final BudgetDao budgetDao;
    private final CategoryDao categoryDao;
    private final StatisticsDao statisticsDao;

    public BudgetService(BudgetDao budgetDao, CategoryDao categoryDao, StatisticsDao statisticsDao) {
        this.budgetDao = budgetDao;
        this.categoryDao = categoryDao;
        this.statisticsDao = statisticsDao;
    }

    public void save(Budget budget) throws SQLException {
        validate(budget);
        budgetDao.save(budget);
    }

    public void delete(long id) throws SQLException {
        budgetDao.delete(id);
    }

    public List<BudgetStatus> getStatuses(YearMonth month) throws SQLException {
        Map<Long, String> names = new HashMap<>();
        for (Category category : categoryDao.findAll()) {
            names.put(category.id(), category.name());
        }

        Map<Long, Long> spent = new HashMap<>();
        for (CategoryTotal total : statisticsDao.findExpensesByCategory(month)) {
            spent.put(total.categoryId(), total.totalCents());
        }

        List<BudgetStatus> statuses = new ArrayList<>();
        for (Budget budget : budgetDao.findByMonth(month)) {
            statuses.add(new BudgetStatus(
                    budget,
                    names.get(budget.categoryId()),
                    spent.getOrDefault(budget.categoryId(), 0L)));
        }
        return statuses;
    }

    private void validate(Budget budget) throws SQLException {
        if (budget.limitCents() <= 0) {
            throw new IllegalArgumentException("Budget limit must be greater than zero.");
        }
        if (budget.month() == null) {
            throw new IllegalArgumentException("Please choose a month.");
        }
        if (!isExpenseCategory(budget.categoryId())) {
            throw new IllegalArgumentException("Please choose an expense category.");
        }
    }

    private boolean isExpenseCategory(long categoryId) throws SQLException {
        for (Category category : categoryDao.findAll()) {
            if (category.id() == categoryId) {
                return category.type() == TransactionType.EXPENSE;
            }
        }
        return false;
    }
}