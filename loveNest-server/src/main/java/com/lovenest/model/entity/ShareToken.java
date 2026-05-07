package com.lovenest.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("share_token")
public class ShareToken {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String token;
    private String password;
    private LocalDateTime expiresAt;
    private Long viewCount;
    private Integer status;  // 1=active, 0=disabled
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
