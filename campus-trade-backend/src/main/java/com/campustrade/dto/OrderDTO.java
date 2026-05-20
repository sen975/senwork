package com.campustrade.dto;

import jakarta.validation.constraints.AssertTrue;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDTO {

    private Long productId;

    private Long requestId;

    private BigDecimal price;

    private String tradeLocation;

    private LocalDateTime tradeTime;

    private String sourcePath;

    @AssertTrue(message = "商品ID或求购ID不能同时为空")
    public boolean isTargetValid() {
        return productId != null || requestId != null;
    }

    @AssertTrue(message = "求购订单必须填写价格")
    public boolean isPriceValid() {
        return price != null || productId != null;
    }
}
