package com.expensetracker.expense.dao;

import com.expensetracker.expense.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

public interface ExpenseDAO {
    Page<Expense> findAll(Specification<Expense> specification, Pageable pageable);
}
