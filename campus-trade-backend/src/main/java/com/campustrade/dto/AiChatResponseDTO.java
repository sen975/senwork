package com.campustrade.dto;

import lombok.Data;

import java.util.List;

@Data
public class AiChatResponseDTO {

    private boolean enabled;

    private boolean success;

    private String scene;

    private String title;

    private String summary;

    private String answer;

    private List<AiChatProductItemDTO> products;

    private String rawContent;

    private String errorMessage;
}
