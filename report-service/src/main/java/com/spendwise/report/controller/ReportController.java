package com.spendwise.report.controller;

import com.spendwise.report.dto.*;
import com.spendwise.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Report APIs", description = "Financial analytics, spending breakdowns, budget reconciliation, and dashboard endpoints")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    @Operation(summary = "Get overall expense summary metrics")
    public ResponseEntity<ApiResponse<ExpenseSummaryDto>> getSummary(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId) {
        Long targetUserId = headerUserId != null ? headerUserId : userId;
        ExpenseSummaryDto summary = reportService.getSummary(targetUserId);
        return ResponseEntity.ok(ApiResponse.success("Expense summary retrieved successfully", summary));
    }

    @GetMapping("/category-summary")
    @Operation(summary = "Get spending breakdown by category with percentages")
    public ResponseEntity<ApiResponse<List<CategorySummaryDto>>> getCategorySummary(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId) {
        Long targetUserId = headerUserId != null ? headerUserId : userId;
        List<CategorySummaryDto> categorySummary = reportService.getCategorySummary(targetUserId);
        return ResponseEntity.ok(ApiResponse.success("Category summary retrieved successfully", categorySummary));
    }

    @GetMapping("/monthly-summary")
    @Operation(summary = "Get monthly spending aggregation")
    public ResponseEntity<ApiResponse<List<MonthlySummaryDto>>> getMonthlySummary(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId) {
        Long targetUserId = headerUserId != null ? headerUserId : userId;
        List<MonthlySummaryDto> monthlySummary = reportService.getMonthlySummary(targetUserId);
        return ResponseEntity.ok(ApiResponse.success("Monthly summary retrieved successfully", monthlySummary));
    }

    @GetMapping("/budget-reconciliation")
    @Operation(summary = "Reconcile actual spending against category budgets")
    public ResponseEntity<ApiResponse<List<BudgetReconciliationDto>>> getBudgetReconciliation(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        Long targetUserId = headerUserId != null ? headerUserId : userId;
        List<BudgetReconciliationDto> reconciliation = reportService.getBudgetReconciliation(targetUserId, month, year);
        return ResponseEntity.ok(ApiResponse.success("Budget reconciliation retrieved successfully", reconciliation));
    }

    @GetMapping("/trends")
    @Operation(summary = "Get spending trend data")
    public ResponseEntity<ApiResponse<List<SpendingTrendDto>>> getTrends(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "monthly") String interval) {
        Long targetUserId = headerUserId != null ? headerUserId : userId;
        List<SpendingTrendDto> trends = reportService.getSpendingTrends(targetUserId, interval);
        return ResponseEntity.ok(ApiResponse.success("Spending trends retrieved successfully", trends));
    }

    @GetMapping("/top-categories")
    @Operation(summary = "Get top spending categories")
    public ResponseEntity<ApiResponse<List<CategorySummaryDto>>> getTopCategories(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "5") int limit) {
        Long targetUserId = headerUserId != null ? headerUserId : userId;
        List<CategorySummaryDto> topCategories = reportService.getTopCategories(targetUserId, limit);
        return ResponseEntity.ok(ApiResponse.success("Top categories retrieved successfully", topCategories));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get aggregated dashboard summary in a single call for high performance")
    public ResponseEntity<ApiResponse<DashboardSummaryDto>> getDashboardSummary(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(required = false) Long userId) {
        Long targetUserId = headerUserId != null ? headerUserId : userId;
        DashboardSummaryDto dashboard = reportService.getDashboardSummary(targetUserId);
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved successfully", dashboard));
    }
}
