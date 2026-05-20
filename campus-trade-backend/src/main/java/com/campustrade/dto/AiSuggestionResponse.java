package com.campustrade.dto;

import lombok.Data;

@Data
public class AiSuggestionResponse {

    private boolean enabled;

    private boolean success;

    private String scene;

    private String title;

    private String summary;

    private String suggestion;

    private String reason;

    private String rawContent;

    private String errorMessage;
}
