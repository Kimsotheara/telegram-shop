package com.theara.shop.service;

import com.theara.shop.dto.response.CartView;

public interface CartService {
    /** Add one unit of a product to the customer's cart (creates the line if missing). */
    CartView addToCart(Long customerId, Long productId);
    CartView changeQuantity(Long customerId, Long productId, int delta);
    CartView removeFromCart(Long customerId, Long productId);
    CartView getCart(Long customerId);
    void clear(Long customerId);
}
