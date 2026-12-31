package com.dhilal.financetracker.service;

import com.dhilal.financetracker.dao.DatabaseTest;
import com.dhilal.financetracker.dao.SqliteStatisticsDao;
import com.dhilal.financetracker.dao.SqliteTransactionDao;
import com.dhilal.financetracker.dao.TransactionDao;
import com.dhilal.financetracker.model.CategoryTotal;
import com.dhilal.financetracker.model.MonthlySummary;
import com.dhilal.financetracker.model.Transaction;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticsServiceTest extends DatabaseTest {

    private static final long SALARY = 1;
    private static final long FOOD = 2;
    private static final long RENT = 3;
    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    private final TransactionDao transactionDao = new SqliteTransactionDao();
    private final StatisticsService service = new StatisticsService(new SqliteStatisticsDao());

    @Test
    void summaryCalculatesIncomeExpensesAndSavings() throws SQLException {
        add(200000, LocalDate.of(2026, 12, 1), SALARY);
        add(80000, LocalDate.of(2026, 12, 2), RENT);
        add(1250, LocalDate.of(2026, 12, 31), FOOD);
        add(9999, LocalDate.of(2026, 11, 30), FOOD);

        MonthlySummary summary = service.getSummary(DECEMBER);

        assertEquals(200000, summary.incomeCents());
        assertEquals(81250, summary.expenseCents());
        assertEquals(118750, summary.savingsCents());
    }

    @Test
    void emptyMonthHasZeroTotals() throws SQLException {
        assertEquals(new MonthlySummary(DECEMBER, 0, 0), service.getSummary(DECEMBER));
        assertTrue(service.getExpensesByCategory(DECEMBER).isEmpty());
    }

    @Test
    void savingsCanBeNegative() throws SQLException {
        add(5000, LocalDate.of(2026, 12, 5), FOOD);

        assertEquals(-5000, service.getSummary(DECEMBER).savingsCents());
    }

    @Test
    void expensesAreGroupedByCategoryBiggestFirst() throws SQLException {
        add(200000, LocalDate.of(2026, 12, 1), SALARY);
        add(1000, LocalDate.of(2026, 12, 3), FOOD);
        add(1500, LocalDate.of(2026, 12, 4), FOOD);
        add(80000, LocalDate.of(2026, 12, 2), RENT);

        assertEquals(List.of(
                new CategoryTotal(RENT, "Rent", 80000),
                new CategoryTotal(FOOD, "Food", 2500)), service.getExpensesByCategory(DECEMBER));
    }

    @Test
    void trendIncludesEmptyMonthsOldestFirst() throws SQLException {
        add(1000, LocalDate.of(2026, 12, 3), FOOD);
        add(2000, LocalDate.of(2027, 2, 3), FOOD);

        assertEquals(List.of(
                new MonthlySummary(DECEMBER, 0, 1000),
                new MonthlySummary(YearMonth.of(2027, 1), 0, 0),
                new MonthlySummary(YearMonth.of(2027, 2), 0, 2000)), service.getTrend(YearMonth.of(2027, 2), 3));
    }

    private void add(long amountCents, LocalDate date, long categoryId) throws SQLException {
        transactionDao.add(new Transaction(0, amountCents, date, "Test", categoryId));
    }
}
