package com.expensetracker.expense.service;

import com.expensetracker.expense.dto.request.CreateExpenseRequest;
import com.expensetracker.expense.dto.request.ExpenseFilterRequest;
import com.expensetracker.expense.dto.request.PageResponse;
import com.expensetracker.expense.dto.response.ExpenseResponse;

public interface ExpenseService {
    ExpenseResponse createExpense(CreateExpenseRequest request);
    ExpenseResponse getExpenseById(Long id);
    PageResponse<ExpenseResponse> getExpenses(ExpenseFilterRequest filter);
}
