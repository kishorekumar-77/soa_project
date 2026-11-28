package com.spendwise.category.controller;

import com.spendwise.category.dto.ApiResponse;
import com.spendwise.category.dto.CategoryRequest;
import com.spendwise.category.dto.CategoryResponse;
import com.spendwise.category.exception.ForbiddenException;
import com.spendwise.category.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Arrays;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Category APIs", description = "Operations for managing expense categories")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "Create a new category (ADMIN only)")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @Valid @RequestBody CategoryRequest request) {
        verifyAdminRole(userRole);
        CategoryResponse response = categoryService.createCategory(request);
        return new ResponseEntity<>(ApiResponse.success("Category created successfully", response), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success("Categories retrieved successfully", categories));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(@PathVariable Long id) {
        CategoryResponse category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success("Category retrieved successfully", category));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing category (ADMIN only)")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        verifyAdminRole(userRole);
        CategoryResponse updated = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(ApiResponse.success("Category updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a category (ADMIN only)")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @PathVariable Long id) {
        verifyAdminRole(userRole);
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deactivated successfully", null));
    }

    /**
     * SECURITY: Verifies that the caller has ADMIN role.
     * Only ADMINs can create, update, or delete categories.
     * Normal USERs can only read categories.
     */
    private void verifyAdminRole(String userRole) {
        if (userRole == null || Arrays.stream(userRole.split(","))
                .map(String::trim)
                .noneMatch("ROLE_ADMIN"::equals)) {
            throw new ForbiddenException("Access denied: Only administrators can manage categories.");
        }
    }
}
