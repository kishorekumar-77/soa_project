package com.spendwise.report.service;

import com.spendwise.report.dto.*;

import java.util.List;

public interface ReportService {
    ExpenseSummaryDto getSummary(Long userId);
    List<CategorySummaryDto> getCategorySummary(Long userId);
    List<MonthlySummaryDto> getMonthlySummary(Long userId);
    List<BudgetReconciliationDto> getBudgetReconciliation(Long userId, Integer month, Integer year);
    List<SpendingTrendDto> getSpendingTrends(Long userId, String interval);
    List<CategorySummaryDto> getTopCategories(Long userId, int limit);
    DashboardSummaryDto getDashboardSummary(Long userId);
}
