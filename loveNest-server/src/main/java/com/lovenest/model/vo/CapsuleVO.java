package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class CapsuleVO {
    private Long id;
    private Long authorId;
    private String authorNickname;
    private String title;
    private String content;
    private String photoUrl;
    private LocalDate unlockDate;
    private Integer isUnlocked;
    private Long daysUntilUnlock;
    private LocalDateTime createTime;
}
