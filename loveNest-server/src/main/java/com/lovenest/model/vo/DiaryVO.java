package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class DiaryVO {
    private Long id;
    private Long authorId;
    private String authorNickname;
    private String content;
    private String mood;
    private String weather;
    private LocalDate diaryDate;
    private LocalDateTime createTime;
}
