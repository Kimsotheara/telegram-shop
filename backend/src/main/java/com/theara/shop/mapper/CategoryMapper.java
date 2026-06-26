package com.theara.shop.mapper;

import com.theara.shop.dto.response.CategoryResponse;
import com.theara.shop.entity.Category;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryResponse toResponse(Category category);
}
