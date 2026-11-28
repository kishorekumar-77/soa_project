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
public class BudgetReconciliationDto {
    private String category;
    private Long categoryId;
    private String color;
    private BigDecimal budget;
    private BigDecimal actual;
    private BigDecimal variance;
    private double percentageUsed;
    private String status; // UNDER_BUDGET, NEAR_LIMIT, OVER_BUDGET
}
