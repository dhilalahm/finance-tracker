package com.dhilal.financetracker.service;

import com.dhilal.financetracker.dao.DatabaseTest;
import com.dhilal.financetracker.dao.SqliteBudgetDao;
import com.dhilal.financetracker.dao.SqliteCategoryDao;
import com.dhilal.financetracker.dao.SqliteStatisticsDao;
import com.dhilal.financetracker.dao.SqliteTransactionDao;
import com.dhilal.financetracker.model.Budget;
import com.dhilal.financetracker.model.BudgetStatus;
import com.dhilal.financetracker.model.Transaction;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BudgetServiceTest extends DatabaseTest {

    private static final long SALARY = 1;
    private static final long FOOD = 2;
    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    private final BudgetService service = new BudgetService(
            new SqliteBudgetDao(), new SqliteCategoryDao(), new SqliteStatisticsDao());

    @Test
    void statusShowsSpentRemainingAndPercent() throws SQLException {
        service.save(new Budget(0, FOOD, DECEMBER, 20000));
        spendOnFood(5000, LocalDate.of(2026, 12, 10));
        spendOnFood(9999, LocalDate.of(2026, 11, 10));

        BudgetStatus status = service.getStatuses(DECEMBER).get(0);

        assertEquals("Food", status.categoryName());
        assertEquals(5000, status.spentCents());
        assertEquals(15000, status.remainingCents());
        assertEquals(25, status.percentUsed());
        assertFalse(status.isOverLimit());
    }

    @Test
    void budgetWithoutSpendingIsZeroPercentUsed() throws SQLException {
        service.save(new Budget(0, FOOD, DECEMBER, 20000));

        BudgetStatus status = service.getStatuses(DECEMBER).get(0);

        assertEquals(0, status.spentCents());
        assertEquals(0, status.percentUsed());
    }

    @Test
    void spendingExactlyTheLimitIsNotOver() throws SQLException {
        service.save(new Budget(0, FOOD, DECEMBER, 20000));
        spendOnFood(20000, LocalDate.of(2026, 12, 10));

        BudgetStatus status = service.getStatuses(DECEMBER).get(0);

        assertEquals(100, status.percentUsed());
        assertFalse(status.isOverLimit());
    }

    @Test
    void spendingMoreThanTheLimitIsOver() throws SQLException {
        service.save(new Budget(0, FOOD, DECEMBER, 20000));
        spendOnFood(25000, LocalDate.of(2026, 12, 10));

        BudgetStatus status = service.getStatuses(DECEMBER).get(0);

        assertEquals(125, status.percentUsed());
        assertEquals(-5000, status.remainingCents());
        assertTrue(status.isOverLimit());
    }

    @Test
    void saveRejectsInvalidBudgets() throws SQLException {
        assertRejected(new Budget(0, FOOD, DECEMBER, 0));
        assertRejected(new Budget(0, FOOD, null, 20000));
        assertRejected(new Budget(0, SALARY, DECEMBER, 20000));
        assertRejected(new Budget(0, 999, DECEMBER, 20000));

        assertTrue(service.getStatuses(DECEMBER).isEmpty());
    }

    private void assertRejected(Budget budget) {
        assertThrows(IllegalArgumentException.class, () -> service.save(budget));
    }

    private void spendOnFood(long amountCents, LocalDate date) throws SQLException {
        new SqliteTransactionDao().add(new Transaction(0, amountCents, date, "Test", FOOD));
    }
}
