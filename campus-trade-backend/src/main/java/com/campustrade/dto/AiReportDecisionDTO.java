package com.campustrade.dto;

import lombok.Data;

@Data
public class AiReportDecisionDTO {

    private boolean enabled;

    private boolean success;

    private String decision;

    private String summary;

    private String reason;

    private String handleResult;

    private String rawContent;

    private String errorMessage;
}
