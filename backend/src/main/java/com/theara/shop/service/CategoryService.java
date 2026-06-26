package com.theara.shop.service;

import com.theara.shop.dto.request.CategoryRequest;
import com.theara.shop.dto.response.CategoryResponse;
import com.theara.shop.entity.Category;

import java.util.List;

public interface CategoryService {
    CategoryResponse createCategory(CategoryRequest request);
    CategoryResponse updateCategory(Long id, CategoryRequest request);
    CategoryResponse getCategoryById(Long id);
    List<CategoryResponse> getCategories();
    void deleteCategory(Long id);

    /** Entities for bot rendering (avoids DTO round-trips inside handlers). */
    List<Category> getActiveCategories();
    Category requireById(Long id);
}
