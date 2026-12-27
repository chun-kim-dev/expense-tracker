package com.expensetracker.expense.controller;

import com.expensetracker.common.api.ApiResponse;
import com.expensetracker.expense.dto.request.CreateExpenseRequest;
import com.expensetracker.expense.dto.request.ExpenseFilterRequest;
import com.expensetracker.expense.dto.request.PageResponse;
import com.expensetracker.expense.dto.response.ExpenseResponse;
import com.expensetracker.expense.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping()
    public ResponseEntity<ApiResponse<ExpenseResponse>>  createExpense(@Valid @RequestBody CreateExpenseRequest request) {
        ExpenseResponse response = expenseService.createExpense(request);

        ApiResponse<ExpenseResponse> apiResponse = ApiResponse.success("Expense created successfully", response);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponse);

    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(@PathVariable Long id) {
        ExpenseResponse response = expenseService.getExpenseById(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success("Expense found successfully", response));
    }

    @GetMapping()
    public ResponseEntity<ApiResponse<PageResponse<ExpenseResponse>>> getExpenses(@Valid @ModelAttribute ExpenseFilterRequest request) {
        PageResponse<ExpenseResponse> response = expenseService.getExpenses(request);

        return  ResponseEntity.ok(
                ApiResponse.success("Expense found successfully",
                        response
                )
        );
    }
}
