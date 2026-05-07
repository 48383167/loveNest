package com.lovenest.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("diary_entry")
public class DiaryEntry {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long authorId;
    private String content;
    private String mood;
    private String weather;
    private LocalDate diaryDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
