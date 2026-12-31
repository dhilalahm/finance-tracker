package com.dhilal.financetracker;

import com.dhilal.financetracker.util.Database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) throws SQLException {
        Database.initialize();

        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT id, name, type FROM categories ORDER BY id")) {
            while (result.next()) {
                System.out.println(result.getInt("id") + " - "
                        + result.getString("name") + " (" + result.getString("type") + ")");
            }
        }
    }
}
