package com.spendwise.expense.service;

import com.spendwise.expense.client.CategoryClient;
import com.spendwise.expense.client.CategoryDto;
import com.spendwise.expense.dto.ApiResponse;
import com.spendwise.expense.dto.ExpenseRequest;
import com.spendwise.expense.dto.ExpenseResponse;
import com.spendwise.expense.entity.Expense;
import com.spendwise.expense.entity.PaymentMethod;
import com.spendwise.expense.exception.BadRequestException;
import com.spendwise.expense.exception.ForbiddenException;
import com.spendwise.expense.exception.ResourceNotFoundException;
import com.spendwise.expense.exception.ServiceUnavailableException;
import com.spendwise.expense.repository.ExpenseRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryClient categoryClient;

    @Override
    public ExpenseResponse createExpense(ExpenseRequest request) {
        validateCategory(request.getCategoryId());

        Expense expense = Expense.builder()
                .userId(request.getUserId())
                .amount(request.getAmount())
                .description(request.getDescription())
                .categoryId(request.getCategoryId())
                .expenseDate(request.getExpenseDate())
                .paymentMethod(request.getPaymentMethod())
                .merchant(request.getMerchant())
                .build();

        Expense saved = expenseRepository.save(expense);
        return mapToResponse(saved);
    }

    @Override
    public List<ExpenseResponse> getAllExpenses(Long userId) {
        List<Expense> expenses;
        if (userId != null) {
            expenses = expenseRepository.findByUserId(userId);
        } else {
            expenses = expenseRepository.findAll();
        }
        return expenses.stream().map(this::mapToResponse).toList();
    }

    @Override
    public Page<ExpenseResponse> getFilteredExpenses(Long userId, Long categoryId, LocalDate startDate, LocalDate endDate,
                                                     PaymentMethod paymentMethod, BigDecimal minAmount, BigDecimal maxAmount,
                                                     Pageable pageable) {
        Specification<Expense> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (userId != null) {
                predicates.add(cb.equal(root.get("userId"), userId));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("categoryId"), categoryId));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("expenseDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("expenseDate"), endDate));
            }
            if (paymentMethod != null) {
                predicates.add(cb.equal(root.get("paymentMethod"), paymentMethod));
            }
            if (minAmount != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("amount"), minAmount));
            }
            if (maxAmount != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("amount"), maxAmount));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Expense> expensePage = expenseRepository.findAll(spec, pageable);
        return expensePage.map(this::mapToResponse);
    }

    @Override
    public ExpenseResponse getExpenseById(Long id, Long authenticatedUserId) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with ID: " + id));
        verifyOwnership(expense, authenticatedUserId);
        return mapToResponse(expense);
    }

    @Override
    public ExpenseResponse updateExpense(Long id, ExpenseRequest request, Long authenticatedUserId) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with ID: " + id));
        verifyOwnership(expense, authenticatedUserId);

        validateCategory(request.getCategoryId());

        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setCategoryId(request.getCategoryId());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setPaymentMethod(request.getPaymentMethod());
        expense.setMerchant(request.getMerchant());
        // userId stays the same — owner cannot be changed

        Expense updated = expenseRepository.save(expense);
        return mapToResponse(updated);
    }

    @Override
    public void deleteExpense(Long id, Long authenticatedUserId) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with ID: " + id));
        verifyOwnership(expense, authenticatedUserId);
        expenseRepository.delete(expense);
    }

    /**
     * SECURITY: Verifies that the authenticated user owns the expense.
     * Prevents IDOR attacks where User A tries to access User B's data.
     */
    private void verifyOwnership(Expense expense, Long authenticatedUserId) {
        if (authenticatedUserId != null && !expense.getUserId().equals(authenticatedUserId)) {
            throw new ForbiddenException("Access denied: You do not own this expense.");
        }
    }

    private void validateCategory(Long categoryId) {
        try {
            ApiResponse<CategoryDto> response = categoryClient.getCategoryById(categoryId);
            if (response == null || !response.isSuccess() || response.getData() == null) {
                throw new BadRequestException("Invalid category ID: " + categoryId);
            }
            if (Boolean.FALSE.equals(response.getData().getActive())) {
                throw new BadRequestException("Inactive categories cannot be assigned to expenses.");
            }
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("Category Service unavailable during validation for categoryId {}: {}", categoryId, e.getMessage());
            throw new ServiceUnavailableException("Category Service is unavailable. Cannot validate category.");
        }
    }

    private ExpenseResponse mapToResponse(Expense expense) {
        String categoryName = "Category #" + expense.getCategoryId();
        String categoryColor = "#3B82F6";

        try {
            ApiResponse<CategoryDto> response = categoryClient.getCategoryById(expense.getCategoryId());
            if (response != null && response.isSuccess() && response.getData() != null) {
                categoryName = response.getData().getName();
                categoryColor = response.getData().getColor();
            }
        } catch (Exception e) {
            log.debug("Could not fetch category details for categoryId {}: {}", expense.getCategoryId(), e.getMessage());
        }

        return ExpenseResponse.builder()
                .id(expense.getId())
                .userId(expense.getUserId())
                .amount(expense.getAmount())
                .description(expense.getDescription())
                .categoryId(expense.getCategoryId())
                .categoryName(categoryName)
                .categoryColor(categoryColor)
                .expenseDate(expense.getExpenseDate())
                .paymentMethod(expense.getPaymentMethod())
                .merchant(expense.getMerchant())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }
}
