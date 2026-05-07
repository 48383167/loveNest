package com.lovenest.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("moment_photo")
public class MomentPhoto {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long momentId;
    private String url;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
