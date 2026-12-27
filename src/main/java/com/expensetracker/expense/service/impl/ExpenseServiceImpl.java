package com.expensetracker.expense.service.impl;

import com.expensetracker.common.exception.ResourceNotFoundException;
import com.expensetracker.expense.dao.ExpenseDAO;
import com.expensetracker.expense.dto.request.CreateExpenseRequest;
import com.expensetracker.expense.dto.request.ExpenseFilterRequest;
import com.expensetracker.expense.dto.request.PageResponse;
import com.expensetracker.expense.dto.response.ExpenseResponse;
import com.expensetracker.expense.entity.Expense;
import com.expensetracker.expense.mapper.ExpenseMapper;
import com.expensetracker.expense.repository.ExpenseRepository;
import com.expensetracker.expense.service.ExpenseService;
import com.expensetracker.expense.specification.ExpenseSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;
    private final ExpenseDAO expenseDAO;

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    @Override
    @Transactional
    public ExpenseResponse createExpense(CreateExpenseRequest request) {

        Expense expense = expenseMapper.toEntity(request);
        Expense savedExpense = expenseRepository.save(expense);

        return expenseMapper.toResponse(savedExpense);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long id) {

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id " + id));

        return expenseMapper.toResponse(expense);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ExpenseResponse> getExpenses(ExpenseFilterRequest filter) {
        // 1. Validate business filters
        validateAmountRange(filter.minAmount(), filter.maxAmount());
        validateDateRange(filter.startDate(), filter.endDate());

        // 2. Build pagination and sorting
        Pageable pageable = createPageable(filter);

        // 3. Build dynamic filtering conditions
        Specification<Expense> specification =
                ExpenseSpecification.filterBy(
                        filter.minAmount(),
                        filter.maxAmount(),
                        filter.startDate(),
                        filter.endDate()
                );

        // 4. Retrieve data through DAO
        Page<Expense> expensePage  = expenseDAO.findAll(specification, pageable);

        // 5. Map entities to response DTOs
        Page<ExpenseResponse> responsePage = expensePage.map(expenseMapper::toResponse);

       // 6. Build pagination response
        return new PageResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages(),
                responsePage.isFirst(),
                responsePage.isLast()
        );
    }

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "createdAt",
            "amount",
            "description"
    );

    private void validateSortParameters(String sortBy, String direction) {

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy
            );
        }

        if (!"ASC".equalsIgnoreCase(direction)
                && !"DESC".equalsIgnoreCase(direction)) {
            throw new IllegalArgumentException(
                    "Invalid sort direction: " + direction
            );
        }
    }

    private int resolvePage(Integer page) {
        return page == null ? DEFAULT_PAGE : page;
    }

    private int resolveSize(Integer size) {
        return size == null ? DEFAULT_SIZE : size;
    }

    private void validateAmountRange(BigDecimal minAmount, BigDecimal maxAmount) {
        if (minAmount != null && maxAmount != null && minAmount.compareTo(maxAmount) > 0) {
            throw new IllegalArgumentException(
                    "Minimum amount cannot exceed maximum amount"
            );
        }
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }
    }

    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must be zero or greater"
            );
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and "
                            + MAX_PAGE_SIZE
            );
        }
    }

    private Pageable createPageable(ExpenseFilterRequest filter) {
        int page = resolvePage(filter.page());
        int size = resolveSize(filter.size());

        validatePagination(page, size);

        String sortBy = filter.sortBy() == null ? "createdAt" : filter.sortBy();
        String direction = filter.direction() == null ? "DESC" : filter.direction();

        validateSortParameters(sortBy, direction);
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);

        return PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

    }
}
