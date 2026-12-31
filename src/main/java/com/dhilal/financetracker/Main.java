package com.dhilal.financetracker;

import com.dhilal.financetracker.model.Category;
import com.dhilal.financetracker.model.Transaction;
import com.dhilal.financetracker.model.TransactionType;
import com.dhilal.financetracker.util.Database;

import java.sql.SQLException;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) throws SQLException {
        Database.initialize();

        Category food = new Category(2, "Food", TransactionType.EXPENSE);
        Transaction lunch = new Transaction(0, 1250, LocalDate.of(2026, 12, 31), "Lunch", food.id());

        System.out.println("Category: " + food);
        System.out.println(lunch);
    }
}