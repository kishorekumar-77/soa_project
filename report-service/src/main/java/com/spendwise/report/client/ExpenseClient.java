package com.spendwise.report.client;

import com.spendwise.report.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "EXPENSE-SERVICE")
public interface ExpenseClient {

    @GetMapping("/api/expenses")
    ApiResponse<List<ExpenseDto>> getExpenses(
            @RequestParam(name = "userId", required = false) Long userId,
            @RequestParam(name = "paged", defaultValue = "false") boolean paged
    );
}
