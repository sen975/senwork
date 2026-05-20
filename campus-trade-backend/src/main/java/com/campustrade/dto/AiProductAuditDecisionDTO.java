package com.campustrade.dto;

import lombok.Data;

@Data
public class AiProductAuditDecisionDTO {

    private boolean enabled;

    private boolean success;

    private String decision;

    private String summary;

    private String reason;

    private String rawContent;

    private String errorMessage;
}
