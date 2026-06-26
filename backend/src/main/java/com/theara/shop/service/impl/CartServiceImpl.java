package com.theara.shop.service.impl;

import com.theara.shop.dto.response.CartView;
import com.theara.shop.entity.CartItem;
import com.theara.shop.entity.Product;
import com.theara.shop.exception.ApiException;
import com.theara.shop.repository.CartItemRepository;
import com.theara.shop.repository.CustomerRepository;
import com.theara.shop.service.CartService;
import com.theara.shop.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductService productService;

    @Override
    @Transactional
    public CartView addToCart(Long customerId, Long productId) {
        Product product = productService.requireById(productId);
        CartItem item = cartItemRepository.findByCustomerIdAndProductId(customerId, productId)
                .orElseGet(() -> {
                    CartItem fresh = new CartItem();
                    fresh.setCustomer(customerRepository.getReferenceById(customerId));
                    fresh.setProduct(product);
                    fresh.setQuantity(0);
                    return fresh;
                });
        guardStock(product, item.getQuantity() + 1);
        item.setQuantity(item.getQuantity() + 1);
        cartItemRepository.save(item);
        return getCart(customerId);
    }

    @Override
    @Transactional
    public CartView changeQuantity(Long customerId, Long productId, int delta) {
        CartItem item = cartItemRepository.findByCustomerIdAndProductId(customerId, productId)
                .orElseThrow(() -> ApiException.notFound("Cart item"));
        int next = item.getQuantity() + delta;
        if (next <= 0) {
            cartItemRepository.delete(item);
        } else {
            guardStock(item.getProduct(), next);
            item.setQuantity(next);
            cartItemRepository.save(item);
        }
        return getCart(customerId);
    }

    @Override
    @Transactional
    public CartView removeFromCart(Long customerId, Long productId) {
        cartItemRepository.findByCustomerIdAndProductId(customerId, productId)
                .ifPresent(cartItemRepository::delete);
        return getCart(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public CartView getCart(Long customerId) {
        List<CartItem> items = cartItemRepository.findByCustomerIdOrderByIdAsc(customerId);
        List<CartView.Line> lines = items.stream().map(i -> {
            BigDecimal unit = i.getProduct().getPrice();
            BigDecimal lineTotal = unit.multiply(BigDecimal.valueOf(i.getQuantity()));
            return new CartView.Line(i.getProduct().getId(), i.getProduct().getName(),
                    unit, i.getQuantity(), lineTotal);
        }).toList();
        BigDecimal total = lines.stream().map(CartView.Line::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int count = lines.stream().mapToInt(CartView.Line::quantity).sum();
        return new CartView(lines, total, count);
    }

    @Override
    @Transactional
    public void clear(Long customerId) {
        cartItemRepository.deleteByCustomerId(customerId);
    }

    private void guardStock(Product product, int requested) {
        if (Boolean.TRUE.equals(product.getIsActive()) && product.getStockQty() != null
                && requested > product.getStockQty()) {
            throw ApiException.conflict("Only " + product.getStockQty() + " of "
                    + product.getName() + " left in stock");
        }
    }
}
