package com.spendwise.report.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseDto {
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private String description;
    private Long categoryId;
    private String categoryName;
    private String categoryColor;
    private LocalDate expenseDate;
    private String paymentMethod;
    private String merchant;
}
