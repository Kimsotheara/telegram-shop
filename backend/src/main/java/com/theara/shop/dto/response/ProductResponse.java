package com.theara.shop.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductResponse {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String description;
    private String imageUrl;
    /** True when an image has been uploaded; fetch it from GET /api/v1/products/{id}/image. */
    private boolean hasImage;
    private BigDecimal price;
    private Integer stockQty;
    private Boolean isActive;
}
