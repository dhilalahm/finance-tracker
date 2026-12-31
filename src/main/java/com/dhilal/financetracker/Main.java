package com.dhilal.financetracker;

import com.dhilal.financetracker.dao.BudgetDao;
import com.dhilal.financetracker.dao.SqliteBudgetDao;
import com.dhilal.financetracker.dao.SqliteCategoryDao;
import com.dhilal.financetracker.model.Budget;
import com.dhilal.financetracker.util.Database;

import java.sql.SQLException;
import java.time.YearMonth;

public class Main {
    public static void main(String[] args) throws SQLException {
        Database.initialize();
        System.out.println("Categories: " + new SqliteCategoryDao().findAll());

        BudgetDao budgetDao = new SqliteBudgetDao();
        YearMonth month = YearMonth.of(2026, 12);

        budgetDao.save(new Budget(0, 2, month, 20000));
        budgetDao.save(new Budget(0, 2, month, 30000));
        System.out.println("Budgets: " + budgetDao.findByMonth(month));

        for (Budget budget : budgetDao.findByMonth(month)) {
            budgetDao.delete(budget.id());
        }
        System.out.println("Budgets after delete: " + budgetDao.findByMonth(month).size());
    }
}
