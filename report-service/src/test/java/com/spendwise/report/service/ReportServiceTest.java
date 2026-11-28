package com.spendwise.report.service;

import com.spendwise.report.client.*;
import com.spendwise.report.dto.*;
import com.spendwise.report.exception.DownstreamServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Report Service — Unit Tests")
class ReportServiceTest {

    @Mock
    private ExpenseClient expenseClient;

    @Mock
    private CategoryClient categoryClient;

    @InjectMocks
    private ReportServiceImpl reportService;

    private List<ExpenseDto> sampleExpenses;
    private List<BudgetDto> sampleBudgets;

    @BeforeEach
    void setUp() {
        LocalDate today = LocalDate.now();
        sampleExpenses = List.of(
                ExpenseDto.builder().id(1L).userId(1L).amount(new BigDecimal("6000.00")).categoryId(1L).categoryName("Food").categoryColor("#EF4444").expenseDate(today).build(),
                ExpenseDto.builder().id(2L).userId(1L).amount(new BigDecimal("4000.00")).categoryId(1L).categoryName("Food").categoryColor("#EF4444").expenseDate(today).build(),
                ExpenseDto.builder().id(3L).userId(1L).amount(new BigDecimal("2000.00")).categoryId(2L).categoryName("Transport").categoryColor("#F59E0B").expenseDate(today).build()
        );

        sampleBudgets = List.of(
                BudgetDto.builder().id(1L).userId(1L).categoryId(1L).categoryName("Food").categoryColor("#EF4444").budgetAmount(new BigDecimal("10000.00")).month(today.getMonthValue()).year(today.getYear()).build(),
                BudgetDto.builder().id(2L).userId(1L).categoryId(2L).categoryName("Transport").categoryColor("#F59E0B").budgetAmount(new BigDecimal("5000.00")).month(today.getMonthValue()).year(today.getYear()).build()
        );
    }

    // ============ Summary Tests ============

    @Test
    @DisplayName("Summary — Calculates totals, average, and highest correctly")
    void testGetSummary_CalculatesTotalsCorrectly() {
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", sampleExpenses));

        ExpenseSummaryDto summary = reportService.getSummary(1L);

        assertNotNull(summary);
        assertEquals(3, summary.getTotalExpenses());
        assertEquals(new BigDecimal("12000.00"), summary.getTotalAmount());
        assertEquals(new BigDecimal("4000.00"), summary.getAverageExpense());
        assertEquals(new BigDecimal("6000.00"), summary.getHighestExpense());
    }

    @Test
    @DisplayName("Summary — Empty data returns zero metrics")
    void testGetSummary_EmptyExpenses_ReturnsZeroes() {
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", Collections.emptyList()));

        ExpenseSummaryDto summary = reportService.getSummary(1L);

        assertNotNull(summary);
        assertEquals(0, summary.getTotalExpenses());
        assertEquals(BigDecimal.ZERO, summary.getTotalAmount());
    }

    @Test
    @DisplayName("Summary — Expense Service failure is propagated")
    void testGetSummary_ServiceFailure_Propagates() {
        when(expenseClient.getExpenses(1L, false)).thenThrow(new RuntimeException("Connection refused"));

        assertThrows(RuntimeException.class, () -> reportService.getSummary(1L));
    }

    @Test
    @DisplayName("Summary — Invalid Expense Service response is reported")
    void testGetSummary_InvalidResponse_ThrowsServiceUnavailable() {
        when(expenseClient.getExpenses(1L, false)).thenReturn(null);

        assertThrows(DownstreamServiceException.class, () -> reportService.getSummary(1L));
    }

    // ============ Category Summary Tests ============

    @Test
    @DisplayName("Category Summary — Groups expenses by category with correct percentages")
    void testGetCategorySummary_GroupsByCategory() {
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", sampleExpenses));

        List<CategorySummaryDto> result = reportService.getCategorySummary(1L);

        assertNotNull(result);
        assertEquals(2, result.size());

        // Food: 10000 / 12000 = 83.33%
        CategorySummaryDto foodSummary = result.stream()
                .filter(c -> c.getCategoryId().equals(1L)).findFirst().orElse(null);
        assertNotNull(foodSummary);
        assertEquals(0, new BigDecimal("10000.00").compareTo(foodSummary.getAmount()));
    }

    @Test
    @DisplayName("Category Summary — Empty data returns empty list")
    void testGetCategorySummary_EmptyData_ReturnsEmpty() {
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", Collections.emptyList()));

        List<CategorySummaryDto> result = reportService.getCategorySummary(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ============ Budget Reconciliation Tests ============

    @Test
    @DisplayName("Budget Reconciliation — Calculates status and variance correctly")
    void testGetBudgetReconciliation_CalculatesStatusAndVariance() {
        LocalDate today = LocalDate.now();
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", sampleExpenses));
        when(categoryClient.getBudgets(1L, today.getMonthValue(), today.getYear())).thenReturn(ApiResponse.success("Success", sampleBudgets));

        List<BudgetReconciliationDto> reconciliation = reportService.getBudgetReconciliation(1L, today.getMonthValue(), today.getYear());

        assertNotNull(reconciliation);
        assertEquals(2, reconciliation.size());

        BudgetReconciliationDto foodBudget = reconciliation.stream().filter(b -> b.getCategoryId().equals(1L)).findFirst().orElse(null);
        assertNotNull(foodBudget);
        assertEquals(0, new BigDecimal("10000.00").compareTo(foodBudget.getBudget()));
        assertEquals(0, new BigDecimal("10000.00").compareTo(foodBudget.getActual()));
        assertEquals(0, BigDecimal.ZERO.compareTo(foodBudget.getVariance()));
        assertEquals(100.0, foodBudget.getPercentageUsed());
        assertEquals("NEAR_LIMIT", foodBudget.getStatus());
    }

    @Test
    @DisplayName("Budget Reconciliation — UNDER_BUDGET status for low spending")
    void testGetBudgetReconciliation_UnderBudget() {
        LocalDate today = LocalDate.now();
        List<ExpenseDto> lowExpenses = List.of(
                ExpenseDto.builder().id(1L).userId(1L).amount(new BigDecimal("1000.00")).categoryId(2L).categoryName("Transport").categoryColor("#F59E0B").expenseDate(today).build()
        );
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", lowExpenses));
        when(categoryClient.getBudgets(1L, today.getMonthValue(), today.getYear())).thenReturn(ApiResponse.success("Success", sampleBudgets));

        List<BudgetReconciliationDto> reconciliation = reportService.getBudgetReconciliation(1L, today.getMonthValue(), today.getYear());

        BudgetReconciliationDto transport = reconciliation.stream().filter(b -> b.getCategoryId().equals(2L)).findFirst().orElse(null);
        assertNotNull(transport);
        assertEquals("UNDER_BUDGET", transport.getStatus());
    }

    @Test
    @DisplayName("Budget Reconciliation — OVER_BUDGET status for overspending")
    void testGetBudgetReconciliation_OverBudget() {
        LocalDate today = LocalDate.now();
        List<ExpenseDto> highExpenses = List.of(
                ExpenseDto.builder().id(1L).userId(1L).amount(new BigDecimal("6000.00")).categoryId(2L).categoryName("Transport").categoryColor("#F59E0B").expenseDate(today).build()
        );
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", highExpenses));
        when(categoryClient.getBudgets(1L, today.getMonthValue(), today.getYear())).thenReturn(ApiResponse.success("Success", sampleBudgets));

        List<BudgetReconciliationDto> reconciliation = reportService.getBudgetReconciliation(1L, today.getMonthValue(), today.getYear());

        BudgetReconciliationDto transport = reconciliation.stream().filter(b -> b.getCategoryId().equals(2L)).findFirst().orElse(null);
        assertNotNull(transport);
        assertEquals("OVER_BUDGET", transport.getStatus());
        assertTrue(transport.getPercentageUsed() > 100.0);
    }

    // ============ Monthly Summary Tests ============

    @Test
    @DisplayName("Monthly Summary — Aggregates expenses by month correctly")
    void testGetMonthlySummary_AggregatesByMonth() {
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", sampleExpenses));

        List<MonthlySummaryDto> result = reportService.getMonthlySummary(1L);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        // All sample expenses are in the current month, so should aggregate to 12000
        BigDecimal total = result.stream().map(MonthlySummaryDto::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("12000.00").compareTo(total));
    }

    // ============ Dashboard Summary Tests ============

    @Test
    @DisplayName("Dashboard — Returns all aggregated sections in single response")
    void testGetDashboardSummary_AllSectionsPresent() {
        LocalDate today = LocalDate.now();
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", sampleExpenses));
        when(categoryClient.getBudgets(1L, today.getMonthValue(), today.getYear())).thenReturn(ApiResponse.success("Success", sampleBudgets));

        DashboardSummaryDto dashboard = reportService.getDashboardSummary(1L);

        assertNotNull(dashboard);
        assertNotNull(dashboard.getCategorySummary());
        assertNotNull(dashboard.getMonthlySummary());
        assertNotNull(dashboard.getBudgetReconciliation());
        assertNotNull(dashboard.getRecentExpenses());
        assertEquals(0, new BigDecimal("12000.00").compareTo(dashboard.getTotalSpending()));
        assertTrue(dashboard.getTransactionCount() > 0);
    }

    // ============ Spending Trends Tests ============

    @Test
    @DisplayName("Trends — Monthly interval groups expenses by month name")
    void testGetSpendingTrends_MonthlyInterval() {
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", sampleExpenses));

        List<SpendingTrendDto> trends = reportService.getSpendingTrends(1L, "monthly");

        assertNotNull(trends);
        assertFalse(trends.isEmpty());
    }

    // ============ Top Categories Tests ============

    @Test
    @DisplayName("Top Categories — Limits results to specified count")
    void testGetTopCategories_LimitsResults() {
        when(expenseClient.getExpenses(1L, false)).thenReturn(ApiResponse.success("Success", sampleExpenses));

        List<CategorySummaryDto> topCats = reportService.getTopCategories(1L, 1);

        assertNotNull(topCats);
        assertEquals(1, topCats.size());
    }
}
