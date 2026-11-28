package com.spendwise.expense.dto;

import com.spendwise.expense.entity.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseResponse {
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private String description;
    private Long categoryId;
    private String categoryName;
    private String categoryColor;
    private LocalDate expenseDate;
    private PaymentMethod paymentMethod;
    private String merchant;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
