package com.spendwise.category.service;

import com.spendwise.category.dto.CategoryRequest;
import com.spendwise.category.dto.CategoryResponse;
import com.spendwise.category.entity.Category;
import com.spendwise.category.exception.DuplicateResourceException;
import com.spendwise.category.exception.ResourceNotFoundException;
import com.spendwise.category.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Category Service — Unit Tests")
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category sampleCategory;
    private CategoryRequest categoryRequest;

    @BeforeEach
    void setUp() {
        sampleCategory = Category.builder()
                .id(1L)
                .name("Food")
                .description("Dining and Groceries")
                .color("#EF4444")
                .active(true)
                .build();

        categoryRequest = CategoryRequest.builder()
                .name("Food")
                .description("Dining and Groceries")
                .color("#EF4444")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Create — Success: New category with unique name")
    void testCreateCategory_Success() {
        when(categoryRepository.existsByName("Food")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(sampleCategory);

        CategoryResponse response = categoryService.createCategory(categoryRequest);

        assertNotNull(response);
        assertEquals("Food", response.getName());
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    @DisplayName("Create — Failure: Duplicate category name throws DuplicateResourceException")
    void testCreateCategory_DuplicateName_ThrowsException() {
        when(categoryRepository.existsByName("Food")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> categoryService.createCategory(categoryRequest));
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("GetAll — Returns full category taxonomy list")
    void testGetAllCategories_Success() {
        when(categoryRepository.findAll()).thenReturn(List.of(sampleCategory));

        List<CategoryResponse> categories = categoryService.getAllCategories();

        assertFalse(categories.isEmpty());
        assertEquals(1, categories.size());
        assertEquals("Food", categories.get(0).getName());
    }

    @Test
    @DisplayName("GetById — Success: Existing category returned")
    void testGetCategoryById_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));

        CategoryResponse response = categoryService.getCategoryById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Food", response.getName());
    }

    @Test
    @DisplayName("GetById — Failure: Non-existent ID throws ResourceNotFoundException")
    void testGetCategoryById_NotFound_ThrowsException() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategoryById(99L));
    }

    @Test
    @DisplayName("Update — Success: Existing category fields are updated")
    void testUpdateCategory_Success() {
        CategoryRequest updateReq = CategoryRequest.builder()
                .name("Food & Dining").description("Updated description").color("#FF5733").active(true).build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(sampleCategory);

        CategoryResponse updated = categoryService.updateCategory(1L, updateReq);

        assertNotNull(updated);
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    @DisplayName("Delete — Success: Existing category is deactivated")
    void testDeleteCategory_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));
        when(categoryRepository.save(sampleCategory)).thenReturn(sampleCategory);

        assertDoesNotThrow(() -> categoryService.deleteCategory(1L));
        assertFalse(sampleCategory.getActive());
        verify(categoryRepository).save(sampleCategory);
        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    @DisplayName("Delete — Failure: Non-existent ID throws ResourceNotFoundException")
    void testDeleteCategory_NotFound_ThrowsException() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.deleteCategory(99L));
    }
}
