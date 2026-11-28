package com.spendwise.expense.service;

import com.spendwise.expense.dto.ExpenseRequest;
import com.spendwise.expense.dto.ExpenseResponse;
import com.spendwise.expense.entity.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseService {
    ExpenseResponse createExpense(ExpenseRequest request);
    List<ExpenseResponse> getAllExpenses(Long userId);
    Page<ExpenseResponse> getFilteredExpenses(Long userId, Long categoryId, LocalDate startDate, LocalDate endDate,
                                              PaymentMethod paymentMethod, BigDecimal minAmount, BigDecimal maxAmount,
                                              Pageable pageable);
    ExpenseResponse getExpenseById(Long id, Long authenticatedUserId);
    ExpenseResponse updateExpense(Long id, ExpenseRequest request, Long authenticatedUserId);
    void deleteExpense(Long id, Long authenticatedUserId);
}
