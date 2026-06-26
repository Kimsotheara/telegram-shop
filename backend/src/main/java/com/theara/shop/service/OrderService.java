package com.theara.shop.service;

import com.theara.shop.constant.OrderStatus;
import com.theara.shop.dto.response.OrderResponse;
import com.theara.shop.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    /** Convert the customer's current cart into an order, then clear the cart. */
    Order placeOrderFromCart(Long customerId, String deliveryAddress, String phone, String note);

    OrderResponse getOrderById(Long id);
    Page<OrderResponse> getOrders(Pageable pageable);
    OrderResponse updateStatus(Long id, OrderStatus status);
}
