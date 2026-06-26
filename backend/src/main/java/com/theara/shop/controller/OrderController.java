package com.theara.shop.controller;

import com.theara.shop.constant.ErrorCode;
import com.theara.shop.constant.OrderStatus;
import com.theara.shop.dto.response.DefaultResponse;
import com.theara.shop.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/orders")
@Tag(name = "Order", description = "Customer orders placed via the bot")
public class OrderController {
    private final OrderService orderService;

    @Operation(summary = "List orders (paged, newest first)")
    @GetMapping
    public ResponseEntity<?> getOrders(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        return DefaultResponse.withCode(orderService.getOrders(PageRequest.of(page, size)), ErrorCode.SUCCESS);
    }

    @Operation(summary = "Get order by id")
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        return DefaultResponse.withCode(orderService.getOrderById(id), ErrorCode.SUCCESS);
    }

    @Operation(summary = "Update order status")
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return DefaultResponse.withCode(orderService.updateStatus(id, status), ErrorCode.SUCCESS);
    }
}
