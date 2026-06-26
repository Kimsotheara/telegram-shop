package com.theara.shop.service.impl;

import com.theara.shop.dto.request.CategoryRequest;
import com.theara.shop.dto.response.CategoryResponse;
import com.theara.shop.entity.Category;
import com.theara.shop.exception.ApiException;
import com.theara.shop.mapper.CategoryMapper;
import com.theara.shop.repository.CategoryRepository;
import com.theara.shop.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        Category category = new Category();
        apply(category, request);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = requireById(id);
        apply(category, request);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        return categoryMapper.toResponse(requireById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        return categoryRepository.findAll().stream().map(categoryMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = requireById(id);
        category.setIsDeleted(1);
        categoryRepository.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> getActiveCategories() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrderAscNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Category requireById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> ApiException.notFound("Category"));
    }

    private void apply(Category c, CategoryRequest r) {
        c.setName(r.getName());
        c.setIcon(r.getIcon());
        if (r.getSortOrder() != null) c.setSortOrder(r.getSortOrder());
        if (r.getIsActive() != null) c.setIsActive(r.getIsActive());
    }
}
