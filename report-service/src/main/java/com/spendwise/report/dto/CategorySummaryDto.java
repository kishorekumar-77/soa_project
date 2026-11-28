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
public class CategorySummaryDto {
    private String category;
    private Long categoryId;
    private String color;
    private BigDecimal amount;
    private double percentage;
}
