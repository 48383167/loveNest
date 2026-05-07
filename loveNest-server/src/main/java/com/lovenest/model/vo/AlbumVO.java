package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class AlbumVO {
    private Long id;
    private String name;
    private String coverUrl;
    private String description;
    private Integer photoCount;
    private List<Map<String, Object>> photos;
    private LocalDateTime createTime;
}
