package com.dhilal.financetracker.service;

import com.dhilal.financetracker.dao.TransactionDao;
import com.dhilal.financetracker.model.Transaction;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

public class TransactionService {

    private final TransactionDao transactionDao;

    public TransactionService(TransactionDao transactionDao) {
        this.transactionDao = transactionDao;
    }

    public Transaction add(Transaction transaction) throws SQLException {
        validate(transaction);
        return transactionDao.add(transaction);
    }

    public void update(Transaction transaction) throws SQLException {
        validate(transaction);
        transactionDao.update(transaction);
    }

    public void delete(long id) throws SQLException {
        transactionDao.delete(id);
    }

    public List<Transaction> findByMonth(YearMonth month) throws SQLException {
        return transactionDao.findByMonth(month);
    }

    private void validate(Transaction transaction) {
        if (transaction.amountCents() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (transaction.date() == null) {
            throw new IllegalArgumentException("Please choose a date.");
        }
        if (transaction.categoryId() <= 0) {
            throw new IllegalArgumentException("Please choose a category.");
        }
    }
}
