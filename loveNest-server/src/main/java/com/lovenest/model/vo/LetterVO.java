package com.lovenest.model.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class LetterVO {
    private Long id;
    private Long senderId;
    private String senderNickname;
    private String senderAvatar;
    private String title;
    private String content;
    private Integer isSecret;
    private Integer isRead;
    private LocalDateTime createTime;
}
