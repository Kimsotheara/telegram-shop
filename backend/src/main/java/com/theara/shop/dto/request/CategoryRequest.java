package com.theara.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryRequest {
    @NotBlank(message = "name is required")
    private String name;
    private String icon;
    private Integer sortOrder;
    private Boolean isActive;
}
