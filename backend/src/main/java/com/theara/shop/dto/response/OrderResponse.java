package com.theara.shop.dto.response;

import com.theara.shop.constant.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderResponse {
    private Long id;
    private Long customerId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private String phone;
    private String note;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;
}
