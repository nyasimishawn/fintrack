package com.zajabow.fintrack.service;

import com.zajabow.fintrack.dto.response.CategoryResponse;
import com.zajabow.fintrack.entity.Category;

import java.util.List;

public interface CategoryService {
    CategoryResponse createCategory(Category category);
    CategoryResponse getCategoryById(Long id);
    List<CategoryResponse> getUserCategories();
    List<CategoryResponse> getSystemCategories();
    List<CategoryResponse> getCategoriesByType(Category.TransactionType type);
    CategoryResponse updateCategory(Long id, Category category);
    void deleteCategory(Long id);
}