package com.campustrade.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AiChatProductItemDTO {

    private Long productId;

    private String title;

    private BigDecimal price;

    private String coverImage;

    private String routePath;

    private String reason;
}
