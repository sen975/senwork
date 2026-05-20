package com.campustrade.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PurchaseRequestDTO {
    
    @NotBlank(message = "求购标题不能为空")
    private String title;
    
    private String description;
    
    private BigDecimal budgetMin;
    
    private BigDecimal budgetMax;
    
    private String category;
    
    private String images;
    
    private String tradeLocation;
    
    private BigDecimal latitude;
    
    private BigDecimal longitude;
}
