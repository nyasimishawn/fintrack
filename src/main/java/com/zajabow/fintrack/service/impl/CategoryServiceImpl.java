package com.zajabow.fintrack.service.impl;

import com.zajabow.fintrack.dto.mapper.CategoryMapper;
import com.zajabow.fintrack.dto.response.CategoryResponse;
import com.zajabow.fintrack.entity.Category;
import com.zajabow.fintrack.entity.User;
import com.zajabow.fintrack.exception.ResourceNotFoundException;
import com.zajabow.fintrack.exception.UnauthorizedAccessException;
import com.zajabow.fintrack.repository.CategoryRepository;
import com.zajabow.fintrack.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final UserServiceImpl userService;

    @Override
    @Transactional
    public CategoryResponse createCategory(Category category) {
        User user = userService.getAuthenticatedUser();
        category.setUser(user);
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(savedCategory);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        User user = userService.getAuthenticatedUser();
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // System categories are accessible to all, user categories only to owner
        if (category.getUser() != null && !category.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getUserCategories() {
        User user = userService.getAuthenticatedUser();
        List<Category> categories = categoryRepository.findByUserId(user.getId());
        return categories.stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getSystemCategories() {
        List<Category> categories = categoryRepository.findByUserIdIsNull();
        return categories.stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategoriesByType(Category.TransactionType type) {
        User user = userService.getAuthenticatedUser();
        List<Category> categories = categoryRepository.findAvailableCategoriesByTypeForUser(user.getId(), type);
        return categories.stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, Category categoryDetails) {
        User user = userService.getAuthenticatedUser();
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        category.setName(categoryDetails.getName());
        category.setDescription(categoryDetails.getDescription());
        category.setTransactionType(categoryDetails.getTransactionType());

        Category updatedCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(updatedCategory);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        User user = userService.getAuthenticatedUser();
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Access denied");
        }

        categoryRepository.delete(category);
    }
}