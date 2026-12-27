package com.expensetracker.expense.specification;

import com.expensetracker.expense.entity.Expense;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExpenseSpecification {

    private ExpenseSpecification() {}

    public static Specification<Expense> hasMinimumAmount(BigDecimal minAmount) {

        return (root, query, criteriaBuilder) ->{
            if (minAmount == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.greaterThanOrEqualTo(
                    root.get("amount"),
                    minAmount
            );
        };
    }

    public static Specification<Expense> hasMaximumAmount(BigDecimal maxAmount) {
        return ((root, query, criteriaBuilder) -> {
            if (maxAmount == null) {
              return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.lessThanOrEqualTo(
                    root.get("amount"),
                    maxAmount
            );

        });
    }

    public static Specification<Expense> createdAfter(LocalDate dateFrom) {

        return ((root, query, criteriaBuilder) ->
        {
            if (dateFrom == null) {
               return criteriaBuilder.conjunction();
            }

            LocalDateTime dateTimeFrom = dateFrom.atStartOfDay();

            return criteriaBuilder.greaterThanOrEqualTo(
                    root.get("createdAt"),
                    dateTimeFrom
            );

        });
    }

    public static Specification<Expense> createdBeforeNextDay(LocalDate dateTo) {
        return ((root, query, criteriaBuilder) ->{
            if (dateTo == null) {
              return criteriaBuilder.conjunction();
            }
            LocalDateTime dateTimeTo = dateTo
                    .plusDays(1)
                    .atStartOfDay();

            return criteriaBuilder.lessThan(
                    root.get("createdAt"),
                    dateTimeTo
            );
        });
    }

    public static Specification<Expense> filterBy(BigDecimal minAmount, BigDecimal maxAmount, LocalDate fromDate, LocalDate toDate) {

        return Specification
                .where(hasMinimumAmount(minAmount))
                .and(hasMaximumAmount(maxAmount))
                .and(createdAfter(fromDate))
                .and(createdBeforeNextDay(toDate));
    }

}
