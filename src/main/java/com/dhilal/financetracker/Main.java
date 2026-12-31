package com.dhilal.financetracker;

import com.dhilal.financetracker.dao.SqliteTransactionDao;
import com.dhilal.financetracker.dao.TransactionDao;
import com.dhilal.financetracker.model.Transaction;
import com.dhilal.financetracker.util.Database;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;

public class Main {
    public static void main(String[] args) throws SQLException {
        Database.initialize();
        TransactionDao dao = new SqliteTransactionDao();

        Transaction lunch = dao.add(new Transaction(0, 1250, LocalDate.of(2026, 12, 31), "Lunch", 2));
        System.out.println("Added:   " + lunch);

        dao.update(new Transaction(lunch.id(), 1500, lunch.date(), "Lunch and coffee", lunch.categoryId()));
        System.out.println("Updated: " + dao.findById(lunch.id()).orElseThrow());

        System.out.println("In December: " + dao.findByMonth(YearMonth.of(2026, 12)).size());

        dao.delete(lunch.id());
        System.out.println("Still exists after delete: " + dao.findById(lunch.id()).isPresent());
    }
}