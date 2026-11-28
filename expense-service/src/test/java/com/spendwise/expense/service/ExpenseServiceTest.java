package com.spendwise.expense.service;

import com.spendwise.expense.client.CategoryClient;
import com.spendwise.expense.client.CategoryDto;
import com.spendwise.expense.dto.ApiResponse;
import com.spendwise.expense.dto.ExpenseRequest;
import com.spendwise.expense.dto.ExpenseResponse;
import com.spendwise.expense.entity.Expense;
import com.spendwise.expense.entity.PaymentMethod;
import com.spendwise.expense.exception.ForbiddenException;
import com.spendwise.expense.exception.ResourceNotFoundException;
import com.spendwise.expense.exception.ServiceUnavailableException;
import com.spendwise.expense.repository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Expense Service — Unit Tests")
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CategoryClient categoryClient;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private Expense sampleExpense;
    private ExpenseRequest expenseRequest;
    private CategoryDto foodCategory;

    @BeforeEach
    void setUp() {
        sampleExpense = Expense.builder()
                .id(1L)
                .userId(1L)
                .amount(new BigDecimal("500.00"))
                .description("Team Dinner")
                .categoryId(1L)
                .expenseDate(LocalDate.now())
                .paymentMethod(PaymentMethod.UPI)
                .merchant("Restaurant ABC")
                .build();

        expenseRequest = ExpenseRequest.builder()
                .userId(1L)
                .amount(new BigDecimal("500.00"))
                .description("Team Dinner")
                .categoryId(1L)
                .expenseDate(LocalDate.now())
                .paymentMethod(PaymentMethod.UPI)
                .merchant("Restaurant ABC")
                .build();

        foodCategory = CategoryDto.builder().id(1L).name("Food").color("#EF4444").build();
    }

    @Test
    @DisplayName("Create — Success: Valid expense with existing category is saved")
    void testCreateExpense_Success() {
        when(categoryClient.getCategoryById(1L)).thenReturn(ApiResponse.success("Success", foodCategory));
        when(expenseRepository.save(any(Expense.class))).thenReturn(sampleExpense);

        ExpenseResponse response = expenseService.createExpense(expenseRequest);

        assertNotNull(response);
        assertEquals(new BigDecimal("500.00"), response.getAmount());
        assertEquals("Team Dinner", response.getDescription());
        verify(expenseRepository, times(1)).save(any(Expense.class));
    }

    @Test
    @DisplayName("Create — Failure: Category Service unavailable throws ServiceUnavailableException")
    void testCreateExpense_CategoryServiceDown_ThrowsServiceUnavailable() {
        when(categoryClient.getCategoryById(1L)).thenThrow(new RuntimeException("Connection refused"));

        assertThrows(ServiceUnavailableException.class, () -> expenseService.createExpense(expenseRequest));
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    @DisplayName("Create — Failure: Inactive category is rejected")
    void testCreateExpense_InactiveCategory_ThrowsBadRequest() {
        foodCategory.setActive(false);
        when(categoryClient.getCategoryById(1L)).thenReturn(ApiResponse.success("Ok", foodCategory));

        assertThrows(com.spendwise.expense.exception.BadRequestException.class,
                () -> expenseService.createExpense(expenseRequest));
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    @DisplayName("GetById — Success: Owner can access their own expense")
    void testGetExpenseById_OwnerAccess_Success() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));
        when(categoryClient.getCategoryById(1L)).thenReturn(ApiResponse.success("Ok", foodCategory));

        ExpenseResponse response = expenseService.getExpenseById(1L, 1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    @DisplayName("GetById — NotFound: Non-existent ID throws ResourceNotFoundException")
    void testGetExpenseById_NotFound_ThrowsException() {
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> expenseService.getExpenseById(99L, 1L));
    }

    @Test
    @DisplayName("IDOR — GetById: User B cannot read User A's expense (ForbiddenException)")
    void testGetExpenseById_IDOR_ThrowsForbidden() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));

        // sampleExpense.userId = 1L, but authenticatedUserId = 999L
        assertThrows(ForbiddenException.class, () -> expenseService.getExpenseById(1L, 999L));
    }

    @Test
    @DisplayName("Update — Success: Owner can update their own expense")
    void testUpdateExpense_OwnerAccess_Success() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));
        when(categoryClient.getCategoryById(1L)).thenReturn(ApiResponse.success("Ok", foodCategory));
        when(expenseRepository.save(any(Expense.class))).thenReturn(sampleExpense);

        ExpenseRequest updateReq = ExpenseRequest.builder()
                .userId(1L).amount(new BigDecimal("750.00")).description("Updated Dinner")
                .categoryId(1L).expenseDate(LocalDate.now()).paymentMethod(PaymentMethod.CREDIT_CARD)
                .merchant("Fancy Restaurant").build();

        ExpenseResponse updated = expenseService.updateExpense(1L, updateReq, 1L);
        assertNotNull(updated);
        verify(expenseRepository, times(1)).save(any(Expense.class));
    }

    @Test
    @DisplayName("IDOR — Update: User B cannot update User A's expense (ForbiddenException)")
    void testUpdateExpense_IDOR_ThrowsForbidden() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));

        assertThrows(ForbiddenException.class, () ->
                expenseService.updateExpense(1L, expenseRequest, 999L));
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    @DisplayName("Delete — Success: Owner can delete their own expense")
    void testDeleteExpense_OwnerAccess_Success() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));
        doNothing().when(expenseRepository).delete(sampleExpense);

        assertDoesNotThrow(() -> expenseService.deleteExpense(1L, 1L));
        verify(expenseRepository, times(1)).delete(sampleExpense);
    }

    @Test
    @DisplayName("IDOR — Delete: User B cannot delete User A's expense (ForbiddenException)")
    void testDeleteExpense_IDOR_ThrowsForbidden() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));

        assertThrows(ForbiddenException.class, () -> expenseService.deleteExpense(1L, 999L));
        verify(expenseRepository, never()).delete(any(Expense.class));
    }

    @Test
    @DisplayName("GetAll — Returns only the specified user's expenses")
    void testGetAllExpenses_UserIsolation() {
        Expense otherUserExpense = Expense.builder().id(2L).userId(2L).amount(new BigDecimal("100")).categoryId(1L)
                .description("Other").expenseDate(LocalDate.now()).paymentMethod(PaymentMethod.CASH).build();

        when(expenseRepository.findByUserId(1L)).thenReturn(List.of(sampleExpense));

        List<ExpenseResponse> result = expenseService.getAllExpenses(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getUserId());
    }
}
