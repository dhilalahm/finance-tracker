package com.dhilal.financetracker.model;

import java.time.YearMonth;

public record MonthlySummary(YearMonth month, long incomeCents, long expenseCents) {

    public long savingsCents() {
        return incomeCents - expenseCents;
    }
}
