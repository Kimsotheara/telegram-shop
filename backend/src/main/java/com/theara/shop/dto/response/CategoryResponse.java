package com.theara.shop.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryResponse {
    private Long id;
    private String name;
    private String icon;
    private Integer sortOrder;
    private Boolean isActive;
}
