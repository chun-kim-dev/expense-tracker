package com.expensetracker.expense.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseFilterRequest(

        @Min(value = 0, message = "Page must be zero or greater")
        Integer page,

        @Min(value = 1, message = "Page size must be at least 1")
        @Max(value = 100, message = "Page size must not exceed 100")
        Integer size,

        String sortBy,

        String direction,

        @DecimalMin(value = "0.0", message = "Minimum amount cannot be negative")
        BigDecimal minAmount,

        @DecimalMin(value = "0.0", message = "Maximum amount cannot be negative")
        BigDecimal maxAmount,

        LocalDate startDate,

        LocalDate endDate

) {}
