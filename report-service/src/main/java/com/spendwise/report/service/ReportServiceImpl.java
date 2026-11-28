package com.spendwise.report.service;

import com.spendwise.report.client.*;
import com.spendwise.report.dto.*;
import com.spendwise.report.exception.DownstreamServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ExpenseClient expenseClient;
    private final CategoryClient categoryClient;

    @Override
    public ExpenseSummaryDto getSummary(Long userId) {
        List<ExpenseDto> expenses = fetchExpenses(userId);

        if (expenses.isEmpty()) {
            return ExpenseSummaryDto.builder()
                    .totalExpenses(0)
                    .totalAmount(BigDecimal.ZERO)
                    .averageExpense(BigDecimal.ZERO)
                    .highestExpense(BigDecimal.ZERO)
                    .build();
        }

        long count = expenses.size();
        BigDecimal total = expenses.stream()
                .map(ExpenseDto::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avg = total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        BigDecimal max = expenses.stream()
                .map(ExpenseDto::getAmount)
                .filter(Objects::nonNull)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        return ExpenseSummaryDto.builder()
                .totalExpenses(count)
                .totalAmount(total)
                .averageExpense(avg)
                .highestExpense(max)
                .build();
    }

    @Override
    public List<CategorySummaryDto> getCategorySummary(Long userId) {
        List<ExpenseDto> expenses = fetchExpenses(userId);
        if (expenses.isEmpty()) return Collections.emptyList();

        BigDecimal totalSpending = expenses.stream()
                .map(ExpenseDto::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Long, List<ExpenseDto>> grouped = expenses.stream()
                .collect(Collectors.groupingBy(ExpenseDto::getCategoryId));

        List<CategorySummaryDto> result = new ArrayList<>();

        for (Map.Entry<Long, List<ExpenseDto>> entry : grouped.entrySet()) {
            Long categoryId = entry.getKey();
            List<ExpenseDto> catExpenses = entry.getValue();

            BigDecimal catTotal = catExpenses.stream()
                    .map(ExpenseDto::getAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            String catName = catExpenses.get(0).getCategoryName() != null ? catExpenses.get(0).getCategoryName() : "Category #" + categoryId;
            String catColor = catExpenses.get(0).getCategoryColor() != null ? catExpenses.get(0).getCategoryColor() : "#3B82F6";

            double pct = totalSpending.compareTo(BigDecimal.ZERO) > 0
                    ? catTotal.multiply(BigDecimal.valueOf(100)).divide(totalSpending, 2, RoundingMode.HALF_UP).doubleValue()
                    : 0.0;

            result.add(CategorySummaryDto.builder()
                    .category(catName)
                    .categoryId(categoryId)
                    .color(catColor)
                    .amount(catTotal)
                    .percentage(pct)
                    .build());
        }

        result.sort((a, b) -> b.getAmount().compareTo(a.getAmount()));
        return result;
    }

    @Override
    public List<MonthlySummaryDto> getMonthlySummary(Long userId) {
        List<ExpenseDto> expenses = fetchExpenses(userId);
        if (expenses.isEmpty()) return Collections.emptyList();

        Map<String, BigDecimal> monthlyMap = new LinkedHashMap<>();

        for (ExpenseDto exp : expenses) {
            if (exp.getExpenseDate() != null && exp.getAmount() != null) {
                String monthKey = exp.getExpenseDate().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + exp.getExpenseDate().getYear();
                monthlyMap.put(monthKey, monthlyMap.getOrDefault(monthKey, BigDecimal.ZERO).add(exp.getAmount()));
            }
        }

        List<MonthlySummaryDto> result = new ArrayList<>();
        monthlyMap.forEach((key, amount) -> {
            String[] parts = key.split(" ");
            result.add(MonthlySummaryDto.builder()
                    .month(parts[0])
                    .year(Integer.parseInt(parts[1]))
                    .amount(amount)
                    .build());
        });

        return result;
    }

    @Override
    public List<BudgetReconciliationDto> getBudgetReconciliation(Long userId, Integer month, Integer year) {
        LocalDate now = LocalDate.now();
        int targetMonth = month != null ? month : now.getMonthValue();
        int targetYear = year != null ? year : now.getYear();

        List<BudgetDto> budgets = fetchBudgets(userId, targetMonth, targetYear);
        List<ExpenseDto> allExpenses = fetchExpenses(userId);

        List<ExpenseDto> monthlyExpenses = allExpenses.stream()
                .filter(exp -> exp.getExpenseDate() != null
                        && exp.getExpenseDate().getMonthValue() == targetMonth
                        && exp.getExpenseDate().getYear() == targetYear)
                .toList();

        Map<Long, BigDecimal> categorySpendingMap = monthlyExpenses.stream()
                .collect(Collectors.groupingBy(
                        ExpenseDto::getCategoryId,
                        Collectors.reducing(BigDecimal.ZERO, ExpenseDto::getAmount, BigDecimal::add)
                ));

        List<BudgetReconciliationDto> reconciliation = new ArrayList<>();

        for (BudgetDto budget : budgets) {
            BigDecimal actual = categorySpendingMap.getOrDefault(budget.getCategoryId(), BigDecimal.ZERO);
            BigDecimal budgetAmount = budget.getBudgetAmount() != null ? budget.getBudgetAmount() : BigDecimal.ZERO;
            BigDecimal variance = budgetAmount.subtract(actual);

            double percentageUsed = 0.0;
            if (budgetAmount.compareTo(BigDecimal.ZERO) > 0) {
                percentageUsed = actual.multiply(BigDecimal.valueOf(100)).divide(budgetAmount, 2, RoundingMode.HALF_UP).doubleValue();
            } else if (actual.compareTo(BigDecimal.ZERO) > 0) {
                percentageUsed = 100.0;
            }

            String status;
            if (percentageUsed < 80.0) {
                status = "UNDER_BUDGET";
            } else if (percentageUsed <= 100.0) {
                status = "NEAR_LIMIT";
            } else {
                status = "OVER_BUDGET";
            }

            reconciliation.add(BudgetReconciliationDto.builder()
                    .category(budget.getCategoryName() != null ? budget.getCategoryName() : "Category #" + budget.getCategoryId())
                    .categoryId(budget.getCategoryId())
                    .color(budget.getCategoryColor() != null ? budget.getCategoryColor() : "#3B82F6")
                    .budget(budgetAmount)
                    .actual(actual)
                    .variance(variance)
                    .percentageUsed(percentageUsed)
                    .status(status)
                    .build());
        }

        reconciliation.sort((a, b) -> Double.compare(b.getPercentageUsed(), a.getPercentageUsed()));
        return reconciliation;
    }

    @Override
    public List<SpendingTrendDto> getSpendingTrends(Long userId, String interval) {
        List<ExpenseDto> expenses = fetchExpenses(userId);
        Map<String, BigDecimal> trendMap = new LinkedHashMap<>();

        for (ExpenseDto exp : expenses) {
            if (exp.getExpenseDate() != null && exp.getAmount() != null) {
                String key = exp.getExpenseDate().toString();
                if ("monthly".equalsIgnoreCase(interval)) {
                    key = exp.getExpenseDate().getMonth().name() + " " + exp.getExpenseDate().getYear();
                }
                trendMap.put(key, trendMap.getOrDefault(key, BigDecimal.ZERO).add(exp.getAmount()));
            }
        }

        return trendMap.entrySet().stream()
                .map(e -> SpendingTrendDto.builder().period(e.getKey()).amount(e.getValue()).build())
                .collect(Collectors.toList());
    }

    @Override
    public List<CategorySummaryDto> getTopCategories(Long userId, int limit) {
        List<CategorySummaryDto> all = getCategorySummary(userId);
        return all.stream().limit(limit).collect(Collectors.toList());
    }

    @Override
    public DashboardSummaryDto getDashboardSummary(Long userId) {
        ExpenseSummaryDto summary = getSummary(userId);
        List<CategorySummaryDto> catSummary = getCategorySummary(userId);
        List<MonthlySummaryDto> monthSummary = getMonthlySummary(userId);

        LocalDate now = LocalDate.now();
        List<BudgetReconciliationDto> reconciliation = getBudgetReconciliation(userId, now.getMonthValue(), now.getYear());

        List<ExpenseDto> allExpenses = fetchExpenses(userId);
        List<ExpenseDto> recentExpenses = allExpenses.stream()
                .sorted((a, b) -> b.getExpenseDate().compareTo(a.getExpenseDate()))
                .limit(5)
                .collect(Collectors.toList());

        BigDecimal currentMonthSpending = allExpenses.stream()
                .filter(e -> e.getExpenseDate() != null
                        && e.getExpenseDate().getMonthValue() == now.getMonthValue()
                        && e.getExpenseDate().getYear() == now.getYear())
                .map(ExpenseDto::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double totalBudgetUtilization = 0.0;
        if (!reconciliation.isEmpty()) {
            totalBudgetUtilization = reconciliation.stream()
                    .mapToDouble(BudgetReconciliationDto::getPercentageUsed)
                    .average()
                    .orElse(0.0);
            totalBudgetUtilization = Math.round(totalBudgetUtilization * 100.0) / 100.0;
        }

        return DashboardSummaryDto.builder()
                .totalSpending(summary.getTotalAmount())
                .currentMonthSpending(currentMonthSpending)
                .averageExpense(summary.getAverageExpense())
                .transactionCount(summary.getTotalExpenses())
                .budgetUtilization(totalBudgetUtilization)
                .categorySummary(catSummary)
                .monthlySummary(monthSummary)
                .budgetReconciliation(reconciliation)
                .recentExpenses(recentExpenses)
                .build();
    }

    private List<ExpenseDto> fetchExpenses(Long userId) {
        ApiResponse<List<ExpenseDto>> response = expenseClient.getExpenses(userId, false);
        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new DownstreamServiceException("Expense Service returned an invalid response.");
        }
        return response.getData();
    }

    private List<BudgetDto> fetchBudgets(Long userId, Integer month, Integer year) {
        ApiResponse<List<BudgetDto>> response = categoryClient.getBudgets(userId, month, year);
        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new DownstreamServiceException("Category Service returned an invalid response.");
        }
        return response.getData();
    }
}
