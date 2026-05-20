package com.campustrade.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiChatRequestDTO {

    @NotBlank(message = "提问内容不能为空")
    private String message;

    private String category;

    private String conditionLevel;

    @Min(value = 1, message = "推荐数量不能小于1")
    @Max(value = 10, message = "推荐数量不能大于10")
    private Integer limit = 5;
}
