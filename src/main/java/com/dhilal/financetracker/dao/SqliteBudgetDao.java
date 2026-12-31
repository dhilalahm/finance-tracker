package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.Budget;
import com.dhilal.financetracker.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class SqliteBudgetDao implements BudgetDao {

    @Override
    public void save(Budget budget) throws SQLException {
        String sql = """
                INSERT INTO budgets (category_id, month, limit_cents) VALUES (?, ?, ?)
                ON CONFLICT (category_id, month) DO UPDATE SET limit_cents = excluded.limit_cents
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, budget.categoryId());
            statement.setString(2, budget.month().toString());
            statement.setLong(3, budget.limitCents());
            statement.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM budgets WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    @Override
    public List<Budget> findByMonth(YearMonth month) throws SQLException {
        String sql = "SELECT * FROM budgets WHERE month = ? ORDER BY id";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month.toString());
            try (ResultSet result = statement.executeQuery()) {
                List<Budget> budgets = new ArrayList<>();
                while (result.next()) {
                    budgets.add(new Budget(
                            result.getLong("id"),
                            result.getLong("category_id"),
                            YearMonth.parse(result.getString("month")),
                            result.getLong("limit_cents")));
                }
                return budgets;
            }
        }
    }
}