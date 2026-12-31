package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.Category;
import com.dhilal.financetracker.model.TransactionType;
import com.dhilal.financetracker.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqliteCategoryDao implements CategoryDao {

    @Override
    public List<Category> findAll() throws SQLException {
        String sql = "SELECT * FROM categories ORDER BY name";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Category> categories = new ArrayList<>();
            while (result.next()) {
                categories.add(new Category(
                        result.getLong("id"),
                        result.getString("name"),
                        TransactionType.valueOf(result.getString("type"))));
            }
            return categories;
        }
    }
}