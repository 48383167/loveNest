package com.lovenest.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lovenest.model.entity.Moment;

public interface MomentService extends IService<Moment> {
    Long countByUserId(Long userId);
}
