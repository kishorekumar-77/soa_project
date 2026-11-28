package com.spendwise.expense.controller;

import com.spendwise.expense.dto.ApiResponse;
import com.spendwise.expense.dto.ExpenseRequest;
import com.spendwise.expense.dto.ExpenseResponse;
import com.spendwise.expense.entity.PaymentMethod;
import com.spendwise.expense.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@Tag(name = "Expense APIs", description = "Operations for adding, listing, updating, and filtering expenses")
@Slf4j
public class ExpenseController {

    private final ExpenseService expenseService;

    @Value("${server.port}")
    private String serverPort;

    @PostMapping
    @Operation(summary = "Create a new expense entry")
    public ResponseEntity<ApiResponse<ExpenseResponse>> createExpense(
            @RequestHeader("X-User-Id") Long headerUserId,
            @Valid @RequestBody ExpenseRequest request) {
        // SECURITY: Always use the trusted Gateway-injected userId, never client-supplied
        request.setUserId(headerUserId);
        log.info("[INSTANCE:{}] Creating expense for userId={}", serverPort, headerUserId);
        ExpenseResponse response = expenseService.createExpense(request);
        return new ResponseEntity<>(ApiResponse.success("Expense added successfully", response), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get expenses with optional filtering and pagination")
    public ResponseEntity<ApiResponse<Object>> getExpenses(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "expenseDate,desc") String sort,
            @RequestParam(defaultValue = "true") boolean paged) {

        // LOAD BALANCING: Log which instance is handling this request
        log.info("[INSTANCE:{}] Handling GET /api/expenses for userId={}", serverPort, headerUserId);

        // Gateway identity takes precedence; the query parameter supports trusted internal Feign calls.
        Long targetUserId = headerUserId != null ? headerUserId : userId;
        if (targetUserId == null) {
            throw new IllegalArgumentException("Authenticated user is required");
        }

        if (!paged) {
            List<ExpenseResponse> allExpenses = expenseService.getAllExpenses(targetUserId);
            return ResponseEntity.ok(ApiResponse.success("Expenses retrieved successfully", allExpenses));
        }

        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));

        Page<ExpenseResponse> expensePage = expenseService.getFilteredExpenses(
                targetUserId, categoryId, startDate, endDate, paymentMethod, minAmount, maxAmount, pageable
        );

        return ResponseEntity.ok(ApiResponse.success("Expenses retrieved successfully", expensePage));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get expense by ID")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(
            @RequestHeader("X-User-Id") Long headerUserId,
            @PathVariable Long id) {
        // SECURITY: Ownership verified inside service layer
        ExpenseResponse response = expenseService.getExpenseById(id, headerUserId);
        return ResponseEntity.ok(ApiResponse.success("Expense retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing expense")
    public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpense(
            @RequestHeader("X-User-Id") Long headerUserId,
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request) {
        // SECURITY: Always use the trusted Gateway-injected userId
        request.setUserId(headerUserId);
        ExpenseResponse updated = expenseService.updateExpense(id, request, headerUserId);
        return ResponseEntity.ok(ApiResponse.success("Expense updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an expense")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(
            @RequestHeader("X-User-Id") Long headerUserId,
            @PathVariable Long id) {
        // SECURITY: Ownership verified inside service layer
        expenseService.deleteExpense(id, headerUserId);
        return ResponseEntity.ok(ApiResponse.success("Expense deleted successfully", null));
    }
}
