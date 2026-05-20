package com.campustrade.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReportHandleDTO {

    @NotBlank(message = "处理状态不能为空")
    private String status;

    private String handleResult;

    private Integer creditDelta;

    private Integer reportedUserStatus;

    private Boolean forceRefund;
}
