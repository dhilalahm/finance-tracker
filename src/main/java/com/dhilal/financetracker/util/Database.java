package com.dhilal.financetracker.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {

    private static final String CREATE_CATEGORIES = """
            CREATE TABLE IF NOT EXISTS categories (
                id   INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                type TEXT NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
                UNIQUE (name, type)
            )
            """;

    private static final String CREATE_TRANSACTIONS = """
            CREATE TABLE IF NOT EXISTS transactions (
                id           INTEGER PRIMARY KEY,
                amount_cents INTEGER NOT NULL CHECK (amount_cents > 0),
                date         TEXT NOT NULL,
                description  TEXT,
                category_id  INTEGER NOT NULL REFERENCES categories(id)
            )
            """;

    private static final String CREATE_BUDGETS = """
            CREATE TABLE IF NOT EXISTS budgets (
                id          INTEGER PRIMARY KEY,
                category_id INTEGER NOT NULL REFERENCES categories(id),
                month       TEXT NOT NULL,
                limit_cents INTEGER NOT NULL CHECK (limit_cents > 0),
                UNIQUE (category_id, month)
            )
            """;

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        String file = System.getProperty("finance.db", "finance.db");
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public static void initialize() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_CATEGORIES);
            statement.execute(CREATE_TRANSACTIONS);
            statement.execute(CREATE_BUDGETS);
        }
    }
}