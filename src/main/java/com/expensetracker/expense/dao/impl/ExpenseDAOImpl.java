package com.expensetracker.expense.dao.impl;

import com.expensetracker.expense.dao.ExpenseDAO;
import com.expensetracker.expense.entity.Expense;
import com.expensetracker.expense.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
@RequiredArgsConstructor
public class ExpenseDAOImpl implements ExpenseDAO {

    private final ExpenseRepository expenseRepository;

    @Override
    public Page<Expense> findAll(Specification<Expense> specification, Pageable pageable) {

        long totalRows = expenseRepository.count(specification);
        log.info("totalRows: {}", totalRows);
        return expenseRepository.findAll(specification, pageable);
    }
}
