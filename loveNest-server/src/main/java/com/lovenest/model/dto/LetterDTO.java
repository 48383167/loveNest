package com.lovenest.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LetterDTO {
    private String title;
    @NotBlank(message = "内容不能为空")
    private String content;
    private Boolean isSecret;
}
