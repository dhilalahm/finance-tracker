package com.dhilal.financetracker.model;

import java.time.LocalDate;

public record Transaction(long id, long amountCents, LocalDate date,
                          String description, long categoryId) {
}
