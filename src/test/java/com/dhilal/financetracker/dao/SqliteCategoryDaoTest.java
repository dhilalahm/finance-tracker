package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.util.Database;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SqliteCategoryDaoTest extends DatabaseTest {

    @Test
    void defaultCategoriesAreAddedOnlyOnce() throws SQLException {
        Database.initialize();

        assertEquals(6, new SqliteCategoryDao().findAll().size());
    }
}