package com.library.utils;

import java.time.LocalDate;

public final class FineCalculator {
    private FineCalculator() {
    }

    public static int calculateFine(LocalDate returnDate, LocalDate dueDate, int finePerDay) {
        long lateDays = DateUtils.daysBetween(dueDate, returnDate);
        if (lateDays <= 0) {
            return 0;
        }
        return (int) lateDays * finePerDay;
    }
}

