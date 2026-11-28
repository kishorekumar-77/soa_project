package com.spendwise.category.service;

import com.spendwise.category.dto.BudgetRequest;
import com.spendwise.category.dto.BudgetResponse;
import com.spendwise.category.entity.Budget;
import com.spendwise.category.entity.Category;
import com.spendwise.category.exception.DuplicateResourceException;
import com.spendwise.category.exception.ForbiddenException;
import com.spendwise.category.exception.ResourceNotFoundException;
import com.spendwise.category.repository.BudgetRepository;
import com.spendwise.category.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public BudgetResponse createBudget(BudgetRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        Long userId = request.getUserId();

        budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(userId, request.getCategoryId(), request.getMonth(), request.getYear())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Budget for category '" + category.getName() + "' in " + request.getMonth() + "/" + request.getYear() + " already exists!");
                });

        Budget budget = Budget.builder()
                .userId(userId)
                .categoryId(request.getCategoryId())
                .budgetAmount(request.getBudgetAmount())
                .month(request.getMonth())
                .year(request.getYear())
                .build();

        Budget saved = budgetRepository.save(budget);
        return mapToResponse(saved, category);
    }

    @Override
    public List<BudgetResponse> getBudgets(Long userId, Integer month, Integer year) {
        List<Budget> budgets;
        if (userId != null && month != null && year != null) {
            budgets = budgetRepository.findByUserIdAndMonthAndYear(userId, month, year);
        } else if (userId != null) {
            budgets = budgetRepository.findByUserId(userId);
        } else if (month != null && year != null) {
            budgets = budgetRepository.findByMonthAndYear(month, year);
        } else {
            budgets = budgetRepository.findAll();
        }

        return budgets.stream()
                .map(budget -> {
                    Category category = categoryRepository.findById(budget.getCategoryId()).orElse(null);
                    return mapToResponse(budget, category);
                })
                .collect(Collectors.toList());
    }

    @Override
    public BudgetResponse getBudgetById(Long id, Long authenticatedUserId) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with ID: " + id));
        verifyOwnership(budget, authenticatedUserId);
        Category category = categoryRepository.findById(budget.getCategoryId()).orElse(null);
        return mapToResponse(budget, category);
    }

    @Override
    public BudgetResponse updateBudget(Long id, BudgetRequest request, Long authenticatedUserId) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with ID: " + id));
        verifyOwnership(budget, authenticatedUserId);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        budget.setCategoryId(request.getCategoryId());
        budget.setBudgetAmount(request.getBudgetAmount());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());
        // userId stays the same — owner cannot be changed

        Budget updated = budgetRepository.save(budget);
        return mapToResponse(updated, category);
    }

    @Override
    public void deleteBudget(Long id, Long authenticatedUserId) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with ID: " + id));
        verifyOwnership(budget, authenticatedUserId);
        budgetRepository.delete(budget);
    }

    /**
     * SECURITY: Verifies that the authenticated user owns the budget.
     * Prevents IDOR attacks.
     */
    private void verifyOwnership(Budget budget, Long authenticatedUserId) {
        if (authenticatedUserId != null && !budget.getUserId().equals(authenticatedUserId)) {
            throw new ForbiddenException("Access denied: You do not own this budget.");
        }
    }

    private BudgetResponse mapToResponse(Budget budget, Category category) {
        return BudgetResponse.builder()
                .id(budget.getId())
                .userId(budget.getUserId())
                .categoryId(budget.getCategoryId())
                .categoryName(category != null ? category.getName() : "Unknown Category")
                .categoryColor(category != null ? category.getColor() : "#6B7280")
                .budgetAmount(budget.getBudgetAmount())
                .month(budget.getMonth())
                .year(budget.getYear())
                .createdAt(budget.getCreatedAt())
                .updatedAt(budget.getUpdatedAt())
                .build();
    }
}
