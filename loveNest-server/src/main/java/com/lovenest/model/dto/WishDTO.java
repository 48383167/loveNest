package com.lovenest.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WishDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String description;
    private String category;
    private Integer priority;
    private String status;
}
