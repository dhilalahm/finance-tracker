package com.dhilal.financetracker.dao;

import com.dhilal.financetracker.model.Category;

import java.sql.SQLException;
import java.util.List;

public interface CategoryDao {

    List<Category> findAll() throws SQLException;
}