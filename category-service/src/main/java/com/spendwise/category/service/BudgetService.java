package com.spendwise.category.service;

import com.spendwise.category.dto.BudgetRequest;
import com.spendwise.category.dto.BudgetResponse;

import java.util.List;

public interface BudgetService {
    BudgetResponse createBudget(BudgetRequest request);
    List<BudgetResponse> getBudgets(Long userId, Integer month, Integer year);
    BudgetResponse getBudgetById(Long id, Long authenticatedUserId);
    BudgetResponse updateBudget(Long id, BudgetRequest request, Long authenticatedUserId);
    void deleteBudget(Long id, Long authenticatedUserId);
}
