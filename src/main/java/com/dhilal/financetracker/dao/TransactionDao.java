package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.Transaction;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface TransactionDao {

    Transaction add(Transaction transaction) throws SQLException;

    void update(Transaction transaction) throws SQLException;

    void delete(long id) throws SQLException;

    Optional<Transaction> findById(long id) throws SQLException;

    List<Transaction> findByMonth(YearMonth month) throws SQLException;
}
