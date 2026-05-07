package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class MomentVO {
    private Long id;
    private Long authorId;
    private String authorNickname;
    private String authorAvatar;
    private String content;
    private String mood;
    private String moodColor;
    private String location;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private LocalDate momentDate;
    private List<String> photos;
    private LocalDateTime createTime;
}
