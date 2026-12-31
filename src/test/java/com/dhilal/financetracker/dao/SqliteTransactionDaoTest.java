package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.Transaction;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteTransactionDaoTest extends DatabaseTest {

    private static final long FOOD = 2;

    private final TransactionDao dao = new SqliteTransactionDao();

    @Test
    void addSavesTransaction() throws SQLException {
        Transaction saved = dao.add(lunchOn(LocalDate.of(2026, 12, 31)));

        assertTrue(saved.id() > 0);
        assertEquals(saved, dao.findById(saved.id()).orElseThrow());
    }

    @Test
    void updateChangesTransaction() throws SQLException {
        Transaction saved = dao.add(lunchOn(LocalDate.of(2026, 12, 31)));
        Transaction changed = new Transaction(saved.id(), 1500, LocalDate.of(2026, 12, 30), "Dinner", FOOD);

        dao.update(changed);

        assertEquals(changed, dao.findById(saved.id()).orElseThrow());
    }

    @Test
    void deleteRemovesTransaction() throws SQLException {
        Transaction saved = dao.add(lunchOn(LocalDate.of(2026, 12, 31)));

        dao.delete(saved.id());

        assertTrue(dao.findById(saved.id()).isEmpty());
    }

    @Test
    void findByMonthIgnoresOtherMonths() throws SQLException {
        dao.add(lunchOn(LocalDate.of(2026, 11, 30)));
        Transaction first = dao.add(lunchOn(LocalDate.of(2026, 12, 1)));
        Transaction last = dao.add(lunchOn(LocalDate.of(2026, 12, 31)));
        dao.add(lunchOn(LocalDate.of(2027, 1, 1)));

        assertEquals(List.of(last, first), dao.findByMonth(YearMonth.of(2026, 12)));
    }

    @Test
    void addRejectsUnknownCategory() {
        Transaction invalid = new Transaction(0, 1250, LocalDate.of(2026, 12, 31), "Lunch", 999);

        assertThrows(SQLException.class, () -> dao.add(invalid));
    }

    private Transaction lunchOn(LocalDate date) {
        return new Transaction(0, 1250, date, "Lunch", FOOD);
    }
}