package com.theara.shop.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NormalizeResponse<T> {
    private String resultCode;
    private boolean result;
    private String resultMessage;
    private T data;

    public NormalizeResponse(T data) {
        this.data = data;
    }
}
