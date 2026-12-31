package com.dhilal.financetracker.model;

public record BudgetStatus(Budget budget, String categoryName, long spentCents) {

    public long remainingCents() {
        return budget.limitCents() - spentCents;
    }

    public long percentUsed() {
        return spentCents * 100 / budget.limitCents();
    }

    public boolean isOverLimit() {
        return spentCents > budget.limitCents();
    }
}