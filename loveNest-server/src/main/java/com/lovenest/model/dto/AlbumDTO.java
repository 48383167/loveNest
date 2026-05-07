package com.lovenest.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AlbumDTO {
    @NotBlank(message = "名称不能为空")
    private String name;
    private String coverUrl;
    private String description;
}
