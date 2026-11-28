package com.spendwise.category.controller;

import com.spendwise.category.dto.ApiResponse;
import com.spendwise.category.dto.BudgetRequest;
import com.spendwise.category.dto.BudgetResponse;
import com.spendwise.category.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
@Tag(name = "Budget APIs", description = "Operations for managing category budgets")
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    @Operation(summary = "Create a new category budget")
    public ResponseEntity<ApiResponse<BudgetResponse>> createBudget(
            @RequestHeader("X-User-Id") Long headerUserId,
            @Valid @RequestBody BudgetRequest request) {
        // SECURITY: Always use the trusted Gateway-injected userId
        request.setUserId(headerUserId);
        BudgetResponse response = budgetService.createBudget(request);
        return new ResponseEntity<>(ApiResponse.success("Budget created successfully", response), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get list of budgets with optional filtering by month and year")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getBudgets(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        // A verified Gateway identity takes precedence over caller-controlled query parameters.
        Long targetUserId = headerUserId != null ? headerUserId : userId;
        List<BudgetResponse> budgets = budgetService.getBudgets(targetUserId, month, year);
        return ResponseEntity.ok(ApiResponse.success("Budgets retrieved successfully", budgets));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get budget by ID")
    public ResponseEntity<ApiResponse<BudgetResponse>> getBudgetById(
            @RequestHeader("X-User-Id") Long headerUserId,
            @PathVariable Long id) {
        // SECURITY: Ownership verified inside service layer
        BudgetResponse budget = budgetService.getBudgetById(id, headerUserId);
        return ResponseEntity.ok(ApiResponse.success("Budget retrieved successfully", budget));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update budget")
    public ResponseEntity<ApiResponse<BudgetResponse>> updateBudget(
            @RequestHeader("X-User-Id") Long headerUserId,
            @PathVariable Long id,
            @Valid @RequestBody BudgetRequest request) {
        // SECURITY: Always use the trusted Gateway-injected userId
        request.setUserId(headerUserId);
        BudgetResponse updated = budgetService.updateBudget(id, request, headerUserId);
        return ResponseEntity.ok(ApiResponse.success("Budget updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete budget")
    public ResponseEntity<ApiResponse<Void>> deleteBudget(
            @RequestHeader("X-User-Id") Long headerUserId,
            @PathVariable Long id) {
        // SECURITY: Ownership verified inside service layer
        budgetService.deleteBudget(id, headerUserId);
        return ResponseEntity.ok(ApiResponse.success("Budget deleted successfully", null));
    }
}
