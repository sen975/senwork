package com.campustrade.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AiPricingDTO {

    @NotBlank(message = "商品标题不能为空")
    private String title;

    private String description;

    private String category;

    private String conditionLevel;

    @DecimalMin(value = "0.0", inclusive = false, message = "原价必须大于0")
    private BigDecimal originalPrice;
}
