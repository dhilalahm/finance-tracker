package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.CategoryTotal;
import com.dhilal.financetracker.model.TransactionType;
import com.dhilal.financetracker.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class SqliteStatisticsDao implements StatisticsDao {

    @Override
    public long findTotal(YearMonth month, TransactionType type) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(t.amount_cents), 0) AS total
                FROM transactions t
                JOIN categories c ON c.id = t.category_id
                WHERE t.date LIKE ? AND c.type = ?
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month + "-%");
            statement.setString(2, type.name());
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getLong("total");
            }
        }
    }

    @Override
    public List<CategoryTotal> findExpensesByCategory(YearMonth month) throws SQLException {
        String sql = """
                SELECT c.id, c.name, SUM(t.amount_cents) AS total
                FROM transactions t
                JOIN categories c ON c.id = t.category_id
                WHERE t.date LIKE ? AND c.type = 'EXPENSE'
                GROUP BY c.id, c.name
                ORDER BY total DESC, c.name
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month + "-%");
            try (ResultSet result = statement.executeQuery()) {
                List<CategoryTotal> totals = new ArrayList<>();
                while (result.next()) {
                    totals.add(new CategoryTotal(
                            result.getLong("id"),
                            result.getString("name"),
                            result.getLong("total")));
                }
                return totals;
            }
        }
    }
}
