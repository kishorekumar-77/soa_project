package com.spendwise.report.client;

import com.spendwise.report.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "CATEGORY-SERVICE")
public interface CategoryClient {

    @GetMapping("/api/categories")
    ApiResponse<List<CategoryDto>> getAllCategories();

    @GetMapping("/api/budgets")
    ApiResponse<List<BudgetDto>> getBudgets(
            @RequestParam(name = "userId", required = false) Long userId,
            @RequestParam(name = "month", required = false) Integer month,
            @RequestParam(name = "year", required = false) Integer year
    );
}
