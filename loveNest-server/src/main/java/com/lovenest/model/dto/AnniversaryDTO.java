package com.lovenest.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AnniversaryDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String type;
    @NotNull(message = "日期不能为空")
    private LocalDate date;
    private String description;
}
