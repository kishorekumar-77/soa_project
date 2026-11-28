package com.spendwise.expense.client;

import com.spendwise.expense.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "CATEGORY-SERVICE")
public interface CategoryClient {

    @GetMapping("/api/categories/{id}")
    ApiResponse<CategoryDto> getCategoryById(@PathVariable("id") Long id);

    @GetMapping("/api/categories")
    ApiResponse<List<CategoryDto>> getAllCategories();
}
