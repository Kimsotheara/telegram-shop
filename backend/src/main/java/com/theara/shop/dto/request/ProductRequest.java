package com.theara.shop.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductRequest {
    @NotNull(message = "categoryId is required")
    private Long categoryId;

    @NotBlank(message = "name is required")
    private String name;

    private String description;
    private String imageUrl;

    @NotNull(message = "price is required")
    @DecimalMin(value = "0.0", message = "price must be >= 0")
    private BigDecimal price;

    @PositiveOrZero(message = "stockQty must be >= 0")
    private Integer stockQty;

    private Boolean isActive;
}
