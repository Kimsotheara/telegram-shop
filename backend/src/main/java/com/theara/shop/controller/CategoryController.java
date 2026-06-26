package com.theara.shop.controller;

import com.theara.shop.constant.ErrorCode;
import com.theara.shop.dto.request.CategoryRequest;
import com.theara.shop.dto.response.DefaultResponse;
import com.theara.shop.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/categories")
@Tag(name = "Category", description = "Shop category management")
public class CategoryController {
    private final CategoryService categoryService;

    @Operation(summary = "List categories")
    @GetMapping
    public ResponseEntity<?> getCategories() {
        return DefaultResponse.withCode(categoryService.getCategories(), ErrorCode.SUCCESS);
    }

    @Operation(summary = "Get category by id")
    @GetMapping("/{id}")
    public ResponseEntity<?> getCategoryById(@PathVariable Long id) {
        return DefaultResponse.withCode(categoryService.getCategoryById(id), ErrorCode.SUCCESS);
    }

    @Operation(summary = "Create category")
    @PostMapping
    public ResponseEntity<?> createCategory(@Valid @RequestBody CategoryRequest request) {
        return DefaultResponse.withCode(categoryService.createCategory(request), ErrorCode.CREATED);
    }

    @Operation(summary = "Update category")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return DefaultResponse.withCode(categoryService.updateCategory(id, request), ErrorCode.SUCCESS);
    }

    @Operation(summary = "Delete category", description = "Soft-deletes a category.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return DefaultResponse.withCode(null, ErrorCode.SUCCESS);
    }
}
