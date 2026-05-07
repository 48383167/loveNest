package com.lovenest.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("time_capsule")
public class TimeCapsule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long authorId;
    private String title;
    private String content;
    private String photoUrl;
    private LocalDate unlockDate;
    private Integer isUnlocked;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
