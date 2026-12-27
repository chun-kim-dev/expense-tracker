package com.expensetracker.expense.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateExpenseRequest(

        @NotBlank(message = "Description is required")
        @Size(max = 150, message = "Description cannot exceed 150 characters")
        String description,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than zero")
        @Digits(
                integer = 15,
                fraction = 4,
                message = "Amount cannot exceed 15 integer digits and 4 decimal places"
        )
        BigDecimal amount
) {
}
