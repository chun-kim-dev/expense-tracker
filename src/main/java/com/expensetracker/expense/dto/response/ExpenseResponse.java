package com.expensetracker.expense.dto.response;

import java.math.BigDecimal;

public record ExpenseResponse(
        Long id,
        String description,
        BigDecimal amount
) {
}
