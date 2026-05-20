package com.campustrade.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDTO {
    
    @NotBlank(message = "商品标题不能为空")
    private String title;
    
    private String description;
    
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;
    
    private BigDecimal originalPrice;
    
    private String category;
    
    private String conditionLevel;
    
    private String images;
    
    private String tradeLocation;
    
    private BigDecimal latitude;
    
    private BigDecimal longitude;
}
