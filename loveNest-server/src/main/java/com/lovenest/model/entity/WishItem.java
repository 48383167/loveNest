package com.lovenest.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wish_item")
public class WishItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long proposerId;
    private String title;
    private String description;
    private String category;
    private Integer priority;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
