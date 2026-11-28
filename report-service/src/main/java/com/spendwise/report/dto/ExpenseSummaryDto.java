package com.spendwise.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseSummaryDto {
    private long totalExpenses;
    private BigDecimal totalAmount;
    private BigDecimal averageExpense;
    private BigDecimal highestExpense;
}
