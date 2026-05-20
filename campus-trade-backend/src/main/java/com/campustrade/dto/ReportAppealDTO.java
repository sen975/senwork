package com.campustrade.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReportAppealDTO {

    @NotBlank(message = "投诉原因不能为空")
    private String reason;

    private String description;
}
