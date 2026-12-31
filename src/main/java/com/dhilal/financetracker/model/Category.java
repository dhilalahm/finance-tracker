package com.dhilal.financetracker.model;

public record Category(long id, String name, TransactionType type) {

    @Override
    public String toString() {
        return name;
    }
}
