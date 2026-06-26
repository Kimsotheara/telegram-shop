package com.theara.shop.service.impl;

import com.theara.shop.constant.OrderStatus;
import com.theara.shop.dto.response.OrderResponse;
import com.theara.shop.entity.CartItem;
import com.theara.shop.entity.Order;
import com.theara.shop.entity.OrderItem;
import com.theara.shop.entity.Product;
import com.theara.shop.exception.ApiException;
import com.theara.shop.mapper.OrderMapper;
import com.theara.shop.repository.CartItemRepository;
import com.theara.shop.repository.CustomerRepository;
import com.theara.shop.repository.OrderRepository;
import com.theara.shop.repository.ProductRepository;
import com.theara.shop.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public Order placeOrderFromCart(Long customerId, String deliveryAddress, String phone, String note) {
        List<CartItem> cart = cartItemRepository.findByCustomerIdOrderByIdAsc(customerId);
        if (cart.isEmpty()) {
            throw ApiException.badRequest("Your cart is empty");
        }

        Order order = new Order();
        order.setCustomer(customerRepository.getReferenceById(customerId));
        order.setStatus(OrderStatus.PENDING);
        order.setDeliveryAddress(deliveryAddress);
        order.setPhone(phone);
        order.setNote(note);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            Product product = ci.getProduct();
            int qty = ci.getQuantity();
            if (product.getStockQty() != null && qty > product.getStockQty()) {
                throw ApiException.of(com.theara.shop.constant.ErrorCode.OUT_OF_STOCK,
                        "Not enough stock for " + product.getName());
            }
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(qty));

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(qty);
            item.setLineTotal(lineTotal);
            order.addItem(item);

            // decrement stock
            if (product.getStockQty() != null) {
                product.setStockQty(product.getStockQty() - qty);
                productRepository.save(product);
            }
            total = total.add(lineTotal);
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        cartItemRepository.deleteByCustomerId(customerId);
        log.info("Order #{} placed by customer {} for {} items, total {}",
                saved.getId(), customerId, cart.size(), total);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> ApiException.notFound("Order"));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrders(Pageable pageable) {
        return orderRepository.findAllByOrderByIdDesc(pageable).map(orderMapper::toResponse);
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id).orElseThrow(() -> ApiException.notFound("Order"));
        order.setStatus(status);
        return orderMapper.toResponse(orderRepository.save(order));
    }
}
