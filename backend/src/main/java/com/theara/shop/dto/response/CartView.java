package com.theara.shop.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Rendered snapshot of a customer's cart, assembled inside a transaction so the
 * stateless bot handlers can format it without touching lazy associations.
 */
public record CartView(List<Line> lines, BigDecimal total, int itemCount) {

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public record Line(Long productId, String productName, BigDecimal unitPrice,
                       int quantity, BigDecimal lineTotal) {
    }
}
