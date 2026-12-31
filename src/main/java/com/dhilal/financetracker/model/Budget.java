package com.dhilal.financetracker.model;

import java.time.YearMonth;

public record Budget(long id, long categoryId, YearMonth month, long limitCents) {
}


