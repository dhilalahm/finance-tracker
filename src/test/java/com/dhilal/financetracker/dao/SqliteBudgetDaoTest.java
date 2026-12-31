package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.Budget;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteBudgetDaoTest extends DatabaseTest {

    private static final long FOOD = 2;
    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    private final BudgetDao dao = new SqliteBudgetDao();

    @Test
    void saveTwiceUpdatesTheLimit() throws SQLException {
        dao.save(new Budget(0, FOOD, DECEMBER, 20000));
        dao.save(new Budget(0, FOOD, DECEMBER, 30000));

        List<Budget> budgets = dao.findByMonth(DECEMBER);

        assertEquals(1, budgets.size());
        assertEquals(30000, budgets.get(0).limitCents());
    }

    @Test
    void deleteRemovesBudget() throws SQLException {
        dao.save(new Budget(0, FOOD, DECEMBER, 20000));

        dao.delete(dao.findByMonth(DECEMBER).get(0).id());

        assertTrue(dao.findByMonth(DECEMBER).isEmpty());
    }
}