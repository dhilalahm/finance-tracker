package com.dhilal.financetracker.service;

import com.dhilal.financetracker.dao.DatabaseTest;
import com.dhilal.financetracker.dao.SqliteTransactionDao;
import com.dhilal.financetracker.model.Transaction;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionServiceTest extends DatabaseTest {

    private static final long FOOD = 2;
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);
    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    private final TransactionService service = new TransactionService(new SqliteTransactionDao());

    @Test
    void addSavesValidTransaction() throws SQLException {
        Transaction saved = service.add(new Transaction(0, 1250, TODAY, "Lunch", FOOD));

        assertEquals(List.of(saved), service.findByMonth(DECEMBER));
    }

    @Test
    void addRejectsZeroAmount() throws SQLException {
        assertRejected(new Transaction(0, 0, TODAY, "Lunch", FOOD));
    }

    @Test
    void addRejectsNegativeAmount() throws SQLException {
        assertRejected(new Transaction(0, -500, TODAY, "Lunch", FOOD));
    }

    @Test
    void addRejectsMissingDate() throws SQLException {
        assertRejected(new Transaction(0, 1250, null, "Lunch", FOOD));
    }

    @Test
    void addRejectsMissingCategory() throws SQLException {
        assertRejected(new Transaction(0, 1250, TODAY, "Lunch", 0));
    }

    @Test
    void updateRejectsInvalidAmountAndKeepsOldValue() throws SQLException {
        Transaction saved = service.add(new Transaction(0, 1250, TODAY, "Lunch", FOOD));
        Transaction invalid = new Transaction(saved.id(), 0, TODAY, "Lunch", FOOD);

        assertThrows(IllegalArgumentException.class, () -> service.update(invalid));

        assertEquals(List.of(saved), service.findByMonth(DECEMBER));
    }

    private void assertRejected(Transaction transaction) throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> service.add(transaction));
        assertTrue(service.findByMonth(DECEMBER).isEmpty());
    }
}

