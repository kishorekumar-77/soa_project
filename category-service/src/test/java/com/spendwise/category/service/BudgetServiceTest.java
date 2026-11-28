package com.spendwise.category.service;

import com.spendwise.category.dto.BudgetRequest;
import com.spendwise.category.dto.BudgetResponse;
import com.spendwise.category.entity.Budget;
import com.spendwise.category.entity.Category;
import com.spendwise.category.exception.DuplicateResourceException;
import com.spendwise.category.exception.ForbiddenException;
import com.spendwise.category.exception.ResourceNotFoundException;
import com.spendwise.category.repository.BudgetRepository;
import com.spendwise.category.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Budget Service — Unit Tests")
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private BudgetServiceImpl budgetService;

    private Budget sampleBudget;
    private BudgetRequest budgetRequest;
    private Category foodCategory;

    @BeforeEach
    void setUp() {
        foodCategory = Category.builder()
                .id(1L).name("Food").description("Dining").color("#EF4444").active(true).build();

        sampleBudget = Budget.builder()
                .id(1L).userId(1L).categoryId(1L)
                .budgetAmount(new BigDecimal("10000.00"))
                .month(9).year(2026).build();

        budgetRequest = BudgetRequest.builder()
                .userId(1L).categoryId(1L)
                .budgetAmount(new BigDecimal("10000.00"))
                .month(9).year(2026).build();
    }

    @Test
    @DisplayName("Create — Success: New budget for existing category")
    void testCreateBudget_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(foodCategory));
        when(budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(1L, 1L, 9, 2026)).thenReturn(Optional.empty());
        when(budgetRepository.save(any(Budget.class))).thenReturn(sampleBudget);

        BudgetResponse response = budgetService.createBudget(budgetRequest);

        assertNotNull(response);
        assertEquals(new BigDecimal("10000.00"), response.getBudgetAmount());
        verify(budgetRepository, times(1)).save(any(Budget.class));
    }

    @Test
    @DisplayName("Create — Failure: Duplicate budget for same category/month/year throws DuplicateResourceException")
    void testCreateBudget_Duplicate_ThrowsException() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(foodCategory));
        when(budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(1L, 1L, 9, 2026))
                .thenReturn(Optional.of(sampleBudget));

        assertThrows(DuplicateResourceException.class, () -> budgetService.createBudget(budgetRequest));
        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    @DisplayName("Create — Failure: Non-existent category throws ResourceNotFoundException")
    void testCreateBudget_InvalidCategory_ThrowsException() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());
        budgetRequest.setCategoryId(99L);

        assertThrows(ResourceNotFoundException.class, () -> budgetService.createBudget(budgetRequest));
    }

    @Test
    @DisplayName("GetBudgets — Returns budgets filtered by user/month/year")
    void testGetBudgets_ByUserMonthYear() {
        when(budgetRepository.findByUserIdAndMonthAndYear(1L, 9, 2026)).thenReturn(List.of(sampleBudget));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(foodCategory));

        List<BudgetResponse> budgets = budgetService.getBudgets(1L, 9, 2026);

        assertFalse(budgets.isEmpty());
        assertEquals(1, budgets.size());
        assertEquals("Food", budgets.get(0).getCategoryName());
    }

    @Test
    @DisplayName("GetById — Success: Owner can access their own budget")
    void testGetBudgetById_OwnerAccess_Success() {
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(sampleBudget));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(foodCategory));

        BudgetResponse response = budgetService.getBudgetById(1L, 1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    @DisplayName("IDOR — GetById: User B cannot read User A's budget (ForbiddenException)")
    void testGetBudgetById_IDOR_ThrowsForbidden() {
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(sampleBudget));

        assertThrows(ForbiddenException.class, () -> budgetService.getBudgetById(1L, 999L));
    }

    @Test
    @DisplayName("Update — Success: Owner can update their budget amount")
    void testUpdateBudget_OwnerAccess_Success() {
        BudgetRequest updateReq = BudgetRequest.builder()
                .userId(1L).categoryId(1L).budgetAmount(new BigDecimal("15000.00")).month(9).year(2026).build();

        when(budgetRepository.findById(1L)).thenReturn(Optional.of(sampleBudget));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(foodCategory));
        when(budgetRepository.save(any(Budget.class))).thenReturn(sampleBudget);

        BudgetResponse updated = budgetService.updateBudget(1L, updateReq, 1L);

        assertNotNull(updated);
        verify(budgetRepository, times(1)).save(any(Budget.class));
    }

    @Test
    @DisplayName("IDOR — Update: User B cannot update User A's budget (ForbiddenException)")
    void testUpdateBudget_IDOR_ThrowsForbidden() {
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(sampleBudget));

        assertThrows(ForbiddenException.class, () ->
                budgetService.updateBudget(1L, budgetRequest, 999L));
        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    @DisplayName("Delete — Success: Owner can delete their budget")
    void testDeleteBudget_OwnerAccess_Success() {
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(sampleBudget));
        doNothing().when(budgetRepository).delete(sampleBudget);

        assertDoesNotThrow(() -> budgetService.deleteBudget(1L, 1L));
        verify(budgetRepository, times(1)).delete(sampleBudget);
    }

    @Test
    @DisplayName("IDOR — Delete: User B cannot delete User A's budget (ForbiddenException)")
    void testDeleteBudget_IDOR_ThrowsForbidden() {
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(sampleBudget));

        assertThrows(ForbiddenException.class, () -> budgetService.deleteBudget(1L, 999L));
        verify(budgetRepository, never()).delete(any(Budget.class));
    }
}
