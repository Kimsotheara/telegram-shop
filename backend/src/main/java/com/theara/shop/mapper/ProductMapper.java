package com.theara.shop.mapper;

import com.theara.shop.dto.response.ProductResponse;
import com.theara.shop.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "hasImage", expression = "java(product.getImage() != null)")
    ProductResponse toResponse(Product product);
}
