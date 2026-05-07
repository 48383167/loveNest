package com.lovenest.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("love_letter")
public class LoveLetter {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long senderId;
    private String title;
    private String content;
    private Integer isSecret;
    private Integer isRead;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
