package com.campustrade.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubmitVerificationDTO {

    @NotBlank(message = "学号不能为空")
    private String studentId;

    @NotBlank(message = "学校不能为空")
    private String school;
}
