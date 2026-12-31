package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.Transaction;
import com.dhilal.financetracker.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteTransactionDao implements TransactionDao {

    @Override
    public Transaction add(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (amount_cents, date, description, category_id) VALUES (?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setValues(statement, transaction);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Transaction(keys.getLong(1), transaction.amountCents(), transaction.date(),
                        transaction.description(), transaction.categoryId());
            }
        }
    }

    @Override
    public void update(Transaction transaction) throws SQLException {
        String sql = "UPDATE transactions SET amount_cents = ?, date = ?, description = ?, category_id = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setValues(statement, transaction);
            statement.setLong(5, transaction.id());
            statement.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    @Override
    public Optional<Transaction> findById(long id) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(toTransaction(result)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Transaction> findByMonth(YearMonth month) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE date LIKE ? ORDER BY date DESC, id DESC";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month + "-%");
            try (ResultSet result = statement.executeQuery()) {
                List<Transaction> transactions = new ArrayList<>();
                while (result.next()) {
                    transactions.add(toTransaction(result));
                }
                return transactions;
            }
        }
    }

    private void setValues(PreparedStatement statement, Transaction transaction) throws SQLException {
        statement.setLong(1, transaction.amountCents());
        statement.setString(2, transaction.date().toString());
        statement.setString(3, transaction.description());
        statement.setLong(4, transaction.categoryId());
    }

    private Transaction toTransaction(ResultSet result) throws SQLException {
        return new Transaction(
                result.getLong("id"),
                result.getLong("amount_cents"),
                LocalDate.parse(result.getString("date")),
                result.getString("description"),
                result.getLong("category_id"));
    }
}
