package com.lovenest.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class DiaryDTO {
    @NotBlank(message = "内容不能为空")
    private String content;
    private String mood;
    private String weather;
    @NotNull(message = "日期不能为空")
    private LocalDate diaryDate;
}
