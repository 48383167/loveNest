package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class WishVO {
    private Long id;
    private Long proposerId;
    private String proposerNickname;
    private String title;
    private String description;
    private String category;
    private Integer priority;
    private String status;
    private LocalDateTime createTime;
}
