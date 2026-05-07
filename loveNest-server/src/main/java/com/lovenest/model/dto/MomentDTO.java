package com.lovenest.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

@Data
public class MomentDTO {
    @NotBlank(message = "内容不能为空")
    private String content;
    private String mood;
    private String location;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private LocalDate momentDate;
    private List<String> photos;
}
