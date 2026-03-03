package com.zajabow.fintrack.dto.mapper;

import com.zajabow.fintrack.dto.response.CategoryResponse;
import com.zajabow.fintrack.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        if (category == null) return null;

        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setTransactionType(category.getTransactionType());
        response.setIsSystem(category.getIsSystem());
        response.setCreatedAt(category.getCreatedAt());

        if (category.getUser() != null) {
            response.setUserId(category.getUser().getId());
        }

        return response;
    }
}