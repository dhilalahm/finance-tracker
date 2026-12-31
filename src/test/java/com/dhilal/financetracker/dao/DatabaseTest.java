package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.util.Database;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;

public abstract class DatabaseTest {

    @TempDir
    protected Path folder;

    @BeforeEach
    protected void createTestDatabase() throws SQLException {
        System.setProperty("finance.db", folder.resolve("test.db").toString());
        Database.initialize();
    }

    @AfterEach
    protected void stopUsingTestDatabase() {
        System.clearProperty("finance.db");
    }
}