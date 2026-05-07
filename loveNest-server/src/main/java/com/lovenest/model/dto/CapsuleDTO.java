package com.lovenest.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CapsuleDTO {
    @NotBlank(message = "内容不能为空")
    private String content;
    private String title;
    private String photoUrl;
    @NotNull(message = "解锁日期不能为空")
    private LocalDate unlockDate;
}
