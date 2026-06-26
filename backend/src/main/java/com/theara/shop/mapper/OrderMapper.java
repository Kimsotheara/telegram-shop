package com.theara.shop.mapper;

import com.theara.shop.dto.response.OrderItemResponse;
import com.theara.shop.dto.response.OrderResponse;
import com.theara.shop.entity.Order;
import com.theara.shop.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(target = "customerId", source = "customer.id")
    OrderResponse toResponse(Order order);

    @Mapping(target = "productId", source = "product.id")
    OrderItemResponse toItemResponse(OrderItem item);
}
