package com.expensetracker.expense.mapper;
import com.expensetracker.expense.dto.request.CreateExpenseRequest;
import com.expensetracker.expense.dto.request.UpdateExpenseRequest;
import com.expensetracker.expense.dto.response.ExpenseResponse;
import com.expensetracker.expense.entity.Expense;
import org.springframework.stereotype.Component;

@Component
public class ExpenseMapper {

    public Expense toEntity(CreateExpenseRequest request) {
        Expense expense = new Expense();

        expense.setDescription(request.description());
        expense.setAmount(request.amount());

        return expense;
    }

    public void updateEntity(
            UpdateExpenseRequest request,
            Expense expense
    ) {

        expense.setDescription(request.description());
        expense.setAmount(request.amount());
    }

    public ExpenseResponse toResponse(Expense expense) {

        return new ExpenseResponse(
                expense.getId(),
                expense.getDescription(),
                expense.getAmount()
        );
    }
}
