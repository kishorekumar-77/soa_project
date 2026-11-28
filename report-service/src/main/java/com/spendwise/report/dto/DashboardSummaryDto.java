package com.spendwise.report.dto;

import com.spendwise.report.client.ExpenseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryDto {
    private BigDecimal totalSpending;
    private BigDecimal currentMonthSpending;
    private BigDecimal averageExpense;
    private long transactionCount;
    private double budgetUtilization;
    private List<CategorySummaryDto> categorySummary;
    private List<MonthlySummaryDto> monthlySummary;
    private List<BudgetReconciliationDto> budgetReconciliation;
    private List<ExpenseDto> recentExpenses;
}
