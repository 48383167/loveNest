package com.lovenest.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("album_photo")
public class AlbumPhoto {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long albumId;
    private String url;
    private String caption;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
